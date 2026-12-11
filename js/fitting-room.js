/* ============================================================================
 * Wardrobe Muse — Simple Local Virtual Try-On Studio (fitting-room.js)
 * ============================================================================
 * 100% local photo + product preview:
 *   - Upload photo from device gallery (JPG, JPEG, PNG, WEBP up to 10 MB)
 *   - Take a selfie with device camera (Retake / Use Photo + automatic stream cleanup)
 *   - Browse & select outfits from the existing Wardrobe Muse catalogue
 *   - Side-by-side user photo and selected product preview
 *   - Zero external AI services, zero API keys, zero outbound network calls
 * ============================================================================ */

(function () {
    'use strict';

    const MAX_FILE_SIZE_BYTES = 10 * 1024 * 1024; // 10 MB
    const ALLOWED_MIME_TYPES = new Set(['image/jpeg', 'image/jpg', 'image/png', 'image/webp']);
    const ALLOWED_EXTENSIONS = /\.(jpe?g|png|webp)$/i;

    const API_BASE =
        (window.location.protocol === 'http:' || window.location.protocol === 'https:')
            ? '/api'
            : 'http://localhost:8080/api';

    const state = {
        catalog: [],
        activeFilter: 'all',
        searchQuery: '',
        selectedProduct: null,

        selectedPhotoFile: null,
        selectedPhotoDataUrl: null,
        selectedPhotoSource: null, // 'selfie' | 'gallery'

        cameraStream: null,
        pendingSelfieBlob: null,
        pendingSelfieDataUrl: null,

        generatedPhotoDataUrl: null
    };

    const dom = {};

    function cacheDom() {
        const ids = [
            'btnUploadPhoto', 'btnTakeSelfie', 'galleryPhotoInput',
            'photoStage', 'photoEmptyState',
            'cameraLiveView', 'selfieVideo', 'btnCaptureSelfie', 'btnCloseCamera',
            'cameraCaptureReviewView', 'capturedSelfiePreviewImg',
            'btnUseCapturedPhoto', 'btnRetakeSelfie', 'btnCancelCapture',
            'confirmedPhotoView', 'confirmedPhotoSourceBadge', 'userPhotoPreviewImg',
            'photoControlsBar', 'selectedPhotoFilename', 'selectedPhotoDetails',
            'btnChangePhoto', 'btnRetakeFromPreview', 'btnRemovePhoto',
            'photoErrorAlert', 'photoErrorTitle', 'photoErrorMessage',

            'productPreviewCard', 'selectedProductCategoryBadge', 'selectedProductImg',
            'selectedProductName', 'selectedProductBrand', 'selectedProductPrice',
            'selectedProductDetailsLink', 'btnScrollToCatalog', 'btnResetStudio',
            'btnAddSelectedToBag',

            'generatePhotoBar', 'generateStatusText', 'btnGeneratePhoto',
            'generatedPhotoCard', 'generatedPhotoTitle', 'generatedPhotoImg',
            'btnDownloadGenerated', 'btnClearGenerated',

            'catalogSection', 'catalogSearchInput', 'catalogFilterBar', 'fittingCatalogGrid'
        ];
        ids.forEach((id) => {
            dom[id] = document.getElementById(id);
        });
    }

    function notify(message, icon) {
        if (typeof window.showToast === 'function') {
            window.showToast(message, icon || 'fa-person-dress');
        }
    }

    function formatPrice(amount) {
        const num = Number(amount) || 0;
        return '₹' + num.toLocaleString('en-IN');
    }

    function formatBytes(bytes) {
        if (!bytes || bytes < 1024) return (bytes || 0) + ' B';
        if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB';
        return (bytes / (1024 * 1024)).toFixed(2) + ' MB';
    }

    function escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text == null ? '' : String(text);
        return div.innerHTML;
    }

    function formatCategoryLabel(rawCat) {
        const cat = (rawCat || '').toLowerCase();
        if (cat.includes('gown') || cat.includes('dress') || cat.includes('party')) return 'Dresses & Gowns';
        if (cat.includes('saree') || cat.includes('anarkali') || cat.includes('ethnic') || cat.includes('lehenga')) return 'Ethnic & Sarees';
        if (cat.includes('kurti') || cat.includes('top') || cat.includes('blazer') || cat.includes('shirt') || cat.includes('blouse')) return 'Tops & Kurtis';
        if (cat.includes('jeans') || cat.includes('skirt') || cat.includes('trouser') || cat.includes('pant') || cat.includes('bottom')) return 'Bottoms & Denim';
        if (!rawCat) return 'Boutique Apparel';
        return rawCat.charAt(0).toUpperCase() + rawCat.slice(1);
    }

    // =========================================================================
    // 1. PHOTO STAGE VIEW MANAGEMENT
    // =========================================================================

    function setPhotoStageView(view) {
        if (dom.photoEmptyState) dom.photoEmptyState.style.display = view === 'empty' ? 'block' : 'none';
        if (dom.cameraLiveView) dom.cameraLiveView.classList.toggle('active', view === 'camera');
        if (dom.cameraCaptureReviewView) dom.cameraCaptureReviewView.classList.toggle('active', view === 'capture-review');
        if (dom.confirmedPhotoView) dom.confirmedPhotoView.classList.toggle('active', view === 'preview');
        if (dom.photoControlsBar) dom.photoControlsBar.classList.toggle('active', view === 'preview');
    }

    function showPhotoError(title, message) {
        if (!dom.photoErrorAlert) return;
        if (dom.photoErrorTitle) dom.photoErrorTitle.textContent = title;
        if (dom.photoErrorMessage) dom.photoErrorMessage.textContent = message;
        dom.photoErrorAlert.classList.add('active');
    }

    function clearPhotoError() {
        if (dom.photoErrorAlert) dom.photoErrorAlert.classList.remove('active');
    }

    // =========================================================================
    // 2. TAKE A SELFIE (LOCAL CAMERA)
    // =========================================================================

    async function startSelfieCamera() {
        clearPhotoError();

        if (!navigator.mediaDevices || typeof navigator.mediaDevices.getUserMedia !== 'function') {
            const msg = 'Camera access is not supported in this browser. Please use Upload Photo instead.';
            showPhotoError('Camera Not Supported', msg);
            notify(msg, 'fa-circle-exclamation');
            return;
        }

        stopCameraStream(false);
        state.pendingSelfieBlob = null;
        state.pendingSelfieDataUrl = null;

        try {
            let stream;
            try {
                stream = await navigator.mediaDevices.getUserMedia({
                    video: {
                        facingMode: { ideal: 'user' },
                        width: { ideal: 720 },
                        height: { ideal: 960 }
                    },
                    audio: false
                });
            } catch (constraintErr) {
                if (constraintErr && (constraintErr.name === 'OverconstrainedError' || constraintErr.name === 'ConstraintNotSatisfiedError')) {
                    stream = await navigator.mediaDevices.getUserMedia({ video: true, audio: false });
                } else {
                    throw constraintErr;
                }
            }

            state.cameraStream = stream;
            if (dom.selfieVideo) {
                dom.selfieVideo.srcObject = stream;
                if (typeof dom.selfieVideo.play === 'function') {
                    await dom.selfieVideo.play().catch(() => {});
                }
            }
            setPhotoStageView('camera');
            notify('Camera active — click Capture Selfie when ready.', 'fa-camera');
        } catch (err) {
            stopCameraStream(false);
            const name = err && err.name ? err.name : '';
            if (name === 'NotAllowedError' || name === 'PermissionDeniedError' || name === 'SecurityError') {
                showPhotoError(
                    'Camera Permission Denied',
                    'Please allow camera access in your browser settings to take a selfie, or click Upload Photo to pick an image from your gallery.'
                );
                notify('Camera permission denied. You can still upload a photo.', 'fa-lock');
            } else if (name === 'NotFoundError' || name === 'DevicesNotFoundError') {
                showPhotoError(
                    'No Camera Found',
                    'No camera was detected on this device. Please click Upload Photo to choose a photo from your gallery.'
                );
                notify('No camera detected on this device.', 'fa-camera');
            } else {
                showPhotoError(
                    'Could Not Open Camera',
                    (err && err.message) ? err.message : 'Unable to start camera preview. Please try Upload Photo instead.'
                );
                notify('Could not open camera.', 'fa-triangle-exclamation');
            }
        }
    }

    function captureSelfieFrame() {
        clearPhotoError();
        const video = dom.selfieVideo;
        if (!video || !state.cameraStream) {
            showPhotoError('Camera Inactive', 'Please open the camera first.');
            return;
        }

        const width = video.videoWidth || 720;
        const height = video.videoHeight || 960;

        const canvas = document.createElement('canvas');
        canvas.width = width;
        canvas.height = height;
        const ctx = canvas.getContext('2d');
        if (!ctx) return;

        ctx.translate(width, 0);
        ctx.scale(-1, 1);
        ctx.drawImage(video, 0, 0, width, height);

        const dataUrl = canvas.toDataURL('image/jpeg', 0.92);
        state.pendingSelfieDataUrl = dataUrl;

        const showReview = (blob) => {
            state.pendingSelfieBlob = blob;
            if (dom.capturedSelfiePreviewImg) {
                dom.capturedSelfiePreviewImg.src = dataUrl;
            }
            setPhotoStageView('capture-review');
            notify('Selfie captured! Click Use Photo or Retake.', 'fa-camera-retro');
        };

        if (typeof canvas.toBlob === 'function') {
            canvas.toBlob((blob) => {
                showReview(blob || dataUrlToBlob(dataUrl));
            }, 'image/jpeg', 0.92);
        } else {
            showReview(dataUrlToBlob(dataUrl));
        }
    }

    function dataUrlToBlob(dataUrl) {
        const parts = dataUrl.split(',');
        const mimeMatch = parts[0].match(/:(.*?);/);
        const mime = mimeMatch ? mimeMatch[1] : 'image/jpeg';
        const binary = atob(parts[1]);
        const arr = new Uint8Array(binary.length);
        for (let i = 0; i < binary.length; i++) {
            arr[i] = binary.charCodeAt(i);
        }
        return new Blob([arr], { type: mime });
    }

    function retakeSelfie() {
        state.pendingSelfieBlob = null;
        state.pendingSelfieDataUrl = null;
        if (state.cameraStream && state.cameraStream.active) {
            setPhotoStageView('camera');
        } else {
            startSelfieCamera();
        }
    }

    function confirmCapturedSelfie() {
        if (!state.pendingSelfieBlob || !state.pendingSelfieDataUrl) {
            return;
        }
        const selfieFile = new File([state.pendingSelfieBlob], 'camera_selfie.jpg', {
            type: 'image/jpeg',
            lastModified: Date.now()
        });
        const dataUrl = state.pendingSelfieDataUrl;
        state.pendingSelfieBlob = null;
        state.pendingSelfieDataUrl = null;

        stopCameraStream(false);
        applyConfirmedPhoto(selfieFile, dataUrl, 'selfie');
        notify('Selfie added to your fitting preview!', 'fa-circle-check');
    }

    function closeCameraFlow() {
        state.pendingSelfieBlob = null;
        state.pendingSelfieDataUrl = null;
        stopCameraStream(true);
    }

    function stopCameraStream(restoreStageView) {
        if (state.cameraStream) {
            try {
                state.cameraStream.getTracks().forEach((track) => track.stop());
            } catch (e) {
                // Ignore teardown error
            }
            state.cameraStream = null;
        }
        if (dom.selfieVideo) {
            dom.selfieVideo.srcObject = null;
        }
        if (restoreStageView) {
            if (state.selectedPhotoFile && state.selectedPhotoDataUrl) {
                setPhotoStageView('preview');
            } else {
                setPhotoStageView('empty');
            }
        }
    }

    // =========================================================================
    // 3. UPLOAD PHOTO FROM GALLERY (LOCAL ONLY)
    // =========================================================================

    function triggerGalleryPicker() {
        clearPhotoError();
        if (state.cameraStream) {
            stopCameraStream(false);
        }
        if (dom.galleryPhotoInput) {
            dom.galleryPhotoInput.value = '';
            dom.galleryPhotoInput.click();
        }
    }

    function handleGalleryFileSelected(event) {
        clearPhotoError();
        const file = event && event.target && event.target.files ? event.target.files[0] : null;
        if (!file) return;

        const mime = (file.type || '').toLowerCase();
        const validMime = mime ? ALLOWED_MIME_TYPES.has(mime) : false;
        const validExt = ALLOWED_EXTENSIONS.test(file.name || '');

        if (!validMime && !validExt) {
            showPhotoError('Unsupported File Format', 'Please select a JPG, JPEG, PNG, or WEBP image.');
            notify('Please choose a JPG, JPEG, PNG, or WEBP image.', 'fa-circle-exclamation');
            if (dom.galleryPhotoInput) dom.galleryPhotoInput.value = '';
            return;
        }

        if (file.size <= 0) {
            showPhotoError('Empty File', 'Selected file is empty. Please choose another image.');
            return;
        }

        if (file.size > MAX_FILE_SIZE_BYTES) {
            showPhotoError('File Too Large', `Selected image is ${formatBytes(file.size)}. Maximum allowed size is 10 MB.`);
            notify('Photo exceeds 10 MB limit.', 'fa-circle-exclamation');
            if (dom.galleryPhotoInput) dom.galleryPhotoInput.value = '';
            return;
        }

        const reader = new FileReader();
        reader.onload = function (loadEvt) {
            const dataUrl = loadEvt && loadEvt.target ? loadEvt.target.result : null;
            if (!dataUrl) {
                showPhotoError('Read Error', 'Could not load the selected photo.');
                return;
            }
            applyConfirmedPhoto(file, dataUrl, 'gallery');
            notify('Photo loaded! Browse products below to compare outfits.', 'fa-circle-check');
        };
        reader.onerror = function () {
            showPhotoError('Read Error', 'Could not read the selected photo.');
        };
        reader.readAsDataURL(file);
    }

    function applyConfirmedPhoto(file, dataUrl, source) {
        state.selectedPhotoFile = file;
        state.selectedPhotoDataUrl = dataUrl;
        state.selectedPhotoSource = source;

        if (dom.userPhotoPreviewImg) {
            dom.userPhotoPreviewImg.src = dataUrl;
        }
        if (dom.confirmedPhotoSourceBadge) {
            dom.confirmedPhotoSourceBadge.innerHTML = source === 'selfie'
                ? '<i class="fa-solid fa-camera" style="color:#E8B4B8"></i> Your Selfie'
                : '<i class="fa-solid fa-image" style="color:#4ADE80"></i> Your Photo';
        }
        if (dom.selectedPhotoFilename) {
            dom.selectedPhotoFilename.textContent = file.name || (source === 'selfie' ? 'camera_selfie.jpg' : 'uploaded_photo.jpg');
        }
        if (dom.selectedPhotoDetails) {
            dom.selectedPhotoDetails.textContent = `${formatBytes(file.size)} · Local Preview`;
        }

        setPhotoStageView('preview');
        clearPhotoError();
        clearGeneratedPhoto();
        updateGenerateStatus();
    }

    function removeSelectedPhoto(silent) {
        stopCameraStream(false);
        state.selectedPhotoFile = null;
        state.selectedPhotoDataUrl = null;
        state.selectedPhotoSource = null;
        state.pendingSelfieBlob = null;
        state.pendingSelfieDataUrl = null;

        if (dom.galleryPhotoInput) dom.galleryPhotoInput.value = '';
        if (dom.userPhotoPreviewImg) dom.userPhotoPreviewImg.removeAttribute('src');
        if (dom.capturedSelfiePreviewImg) dom.capturedSelfiePreviewImg.removeAttribute('src');

        setPhotoStageView('empty');
        clearPhotoError();
        clearGeneratedPhoto();
        updateGenerateStatus();
        if (!silent) {
            notify('Photo removed.', 'fa-trash-can');
        }
    }

    // =========================================================================
    // 4. BROWSE WARDROBE MUSE CATALOGUE
    // =========================================================================

    async function loadCatalogue(preferredProductId) {
        if (dom.fittingCatalogGrid) {
            dom.fittingCatalogGrid.innerHTML =
                '<div style="grid-column:1/-1;text-align:center;padding:24px;color:#76707E;font-size:15px">' +
                '<i class="fa-solid fa-spinner fa-spin"></i> Loading Wardrobe Muse products…</div>';
        }

        let products = [];
        try {
            const res = await fetch(`${API_BASE}/products`);
            if (res.ok) {
                const data = await res.json();
                if (Array.isArray(data) && data.length > 0) {
                    products = data.map((p) => ({
                        id: p.id || p.productId,
                        name: p.name,
                        brand: p.brand || 'Wardrobe Muse',
                        category: p.category || 'dress',
                        price: p.price || 1499,
                        image: p.image || p.imageUrl || (Array.isArray(p.images) && p.images[0]) || 'images/gown.jpg'
                    }));
                }
            }
        } catch (err) {
            console.warn('Falling back to WM_CATALOG:', err);
        }

        if (products.length === 0 && typeof window.WM_CATALOG !== 'undefined' && Array.isArray(window.WM_CATALOG)) {
            products = window.WM_CATALOG.map((p) => ({
                id: p.id,
                name: p.name,
                brand: p.brand || 'Wardrobe Muse',
                category: p.category || 'dress',
                price: p.price || 1499,
                image: (Array.isArray(p.images) && p.images[0]) || 'images/gown.jpg'
            }));
        }

        state.catalog = products;
        renderCatalogueGrid();

        let initialProduct = null;
        if (preferredProductId) {
            initialProduct = state.catalog.find((p) => String(p.id) === String(preferredProductId));
        }
        if (!initialProduct && state.catalog.length > 0) {
            initialProduct = state.catalog[0];
        }
        if (initialProduct) {
            selectProduct(initialProduct, true);
        }
    }

    function matchesCategoryFilter(product, filter) {
        if (filter === 'all') return true;
        const cat = ((product && product.category) || '').toLowerCase();
        const name = ((product && product.name) || '').toLowerCase();
        if (filter === 'dresses') {
            return cat.includes('dress') || cat.includes('gown') || cat.includes('party') || name.includes('gown') || name.includes('dress');
        }
        if (filter === 'ethnic') {
            return cat.includes('ethnic') || cat.includes('anarkali') || cat.includes('saree') || cat.includes('lehenga') || name.includes('saree') || name.includes('anarkali');
        }
        if (filter === 'tops') {
            return cat.includes('top') || cat.includes('kurti') || cat.includes('blazer') || cat.includes('shirt') || name.includes('kurti') || name.includes('blazer') || name.includes('top');
        }
        if (filter === 'bottoms') {
            return cat.includes('jeans') || cat.includes('pant') || cat.includes('skirt') || cat.includes('trouser') || cat.includes('bottom') || name.includes('jeans') || name.includes('skirt');
        }
        return true;
    }

    function renderCatalogueGrid() {
        const grid = dom.fittingCatalogGrid;
        if (!grid) return;

        const query = state.searchQuery.trim().toLowerCase();
        const filtered = state.catalog.filter((p) => {
            if (!matchesCategoryFilter(p, state.activeFilter)) return false;
            if (!query) return true;
            return (
                (p.name || '').toLowerCase().includes(query) ||
                (p.category || '').toLowerCase().includes(query) ||
                (p.brand || '').toLowerCase().includes(query)
            );
        });

        if (filtered.length === 0) {
            grid.innerHTML =
                '<div style="grid-column:1/-1;text-align:center;padding:30px;color:#554F5E;font-size:15px">' +
                'No matching products found. Try another category or clear your search.</div>';
            return;
        }

        const selectedId = state.selectedProduct ? String(state.selectedProduct.id) : null;
        grid.innerHTML = filtered.map((p) => {
            const isSelected = selectedId === String(p.id);
            return `
                <article class="fr-product-card ${isSelected ? 'selected' : ''}" data-product-id="${escapeHtml(p.id)}" tabindex="0" role="button" aria-pressed="${isSelected ? 'true' : 'false'}">
                    <div class="fr-product-thumb">
                        <img src="${escapeHtml(p.image)}" alt="${escapeHtml(p.name)}" loading="lazy">
                        <span class="fr-selected-check"><i class="fa-solid fa-check"></i> Selected</span>
                    </div>
                    <div class="fr-product-body">
                        <span class="fr-product-cat">${escapeHtml(formatCategoryLabel(p.category))}</span>
                        <h3 class="fr-product-name">${escapeHtml(p.name)}</h3>
                        <div class="fr-product-footer">
                            <span class="fr-product-price">${escapeHtml(formatPrice(p.price))}</span>
                            <span class="fr-select-label">${isSelected ? 'Selected ✓' : 'Preview →'}</span>
                        </div>
                    </div>
                </article>
            `;
        }).join('');

        grid.querySelectorAll('.fr-product-card').forEach((card) => {
            const choose = () => {
                const pid = card.getAttribute('data-product-id');
                const found = state.catalog.find((item) => String(item.id) === String(pid));
                if (found) {
                    selectProduct(found, false);
                    if (dom.productPreviewCard) {
                        dom.productPreviewCard.scrollIntoView({ behavior: 'smooth', block: 'start' });
                    }
                }
            };
            card.addEventListener('click', choose);
            card.addEventListener('keydown', (e) => {
                if (e.key === 'Enter' || e.key === ' ') {
                    e.preventDefault();
                    choose();
                }
            });
        });
    }

    function selectProduct(product, silent) {
        state.selectedProduct = product;

        if (dom.selectedProductImg) {
            dom.selectedProductImg.src = product.image || 'images/gown.jpg';
            dom.selectedProductImg.alt = product.name || 'Selected outfit';
        }
        if (dom.selectedProductCategoryBadge) {
            dom.selectedProductCategoryBadge.innerHTML =
                `<i class="fa-solid fa-sparkles" style="color:#E8B4B8"></i> ${escapeHtml(formatCategoryLabel(product.category))}`;
        }
        if (dom.selectedProductName) {
            dom.selectedProductName.textContent = product.name || 'Boutique Outfit';
        }
        if (dom.selectedProductBrand) {
            dom.selectedProductBrand.textContent = product.brand || 'Wardrobe Muse';
        }
        if (dom.selectedProductPrice) {
            dom.selectedProductPrice.textContent = formatPrice(product.price);
        }
        if (dom.selectedProductDetailsLink) {
            dom.selectedProductDetailsLink.href = `product-details.html?id=${encodeURIComponent(product.id)}`;
        }

        renderCatalogueGrid();
        clearGeneratedPhoto();
        updateGenerateStatus();

        if (!silent) {
            notify(`Previewing "${product.name}".`, 'fa-shirt');
        }
    }

    function updateGenerateStatus() {
        if (!dom.generateStatusText) return;
        if (state.selectedPhotoDataUrl && state.selectedProduct) {
            dom.generateStatusText.innerHTML =
                `Your photo and <strong>${escapeHtml(state.selectedProduct.name)}</strong> are selected — click <strong>Generate Photo</strong> to create your local look preview.`;
        } else if (state.selectedPhotoDataUrl) {
            dom.generateStatusText.textContent = 'Photo ready! Select a product below, then click Generate Photo.';
        } else if (state.selectedProduct) {
            dom.generateStatusText.innerHTML =
                `<strong>${escapeHtml(state.selectedProduct.name)}</strong> selected! Upload a photo or take a selfie, then click <strong>Generate Photo</strong>.`;
        } else {
            dom.generateStatusText.textContent = 'Upload a photo or take a selfie, choose an outfit, then click Generate Photo.';
        }
    }

    function clearGeneratedPhoto() {
        state.generatedPhotoDataUrl = null;
        if (dom.generatedPhotoCard) dom.generatedPhotoCard.classList.remove('active');
        if (dom.generatedPhotoImg) dom.generatedPhotoImg.removeAttribute('src');
    }

    function loadImageElement(src) {
        return new Promise((resolve, reject) => {
            const img = new Image();
            img.onload = () => resolve(img);
            img.onerror = () => reject(new Error('Could not load image: ' + src));
            img.src = src;
        });
    }

    function drawImageCover(ctx, img, x, y, w, h) {
        const imgRatio = img.naturalWidth / Math.max(1, img.naturalHeight);
        const boxRatio = w / Math.max(1, h);
        let sx = 0, sy = 0, sw = img.naturalWidth, sh = img.naturalHeight;
        if (imgRatio > boxRatio) {
            sw = img.naturalHeight * boxRatio;
            sx = (img.naturalWidth - sw) / 2;
        } else {
            sh = img.naturalWidth / boxRatio;
            sy = (img.naturalHeight - sh) / 2;
        }
        ctx.drawImage(img, sx, sy, sw, sh, x, y, w, h);
    }

    async function generateLocalPreviewPhoto() {
        clearPhotoError();
        if (!state.selectedPhotoDataUrl) {
            showPhotoError('Photo Needed', 'Please upload a photo or take a selfie first before clicking Generate Photo.');
            notify('Please upload a photo or take a selfie first.', 'fa-camera');
            if (dom.photoStage) dom.photoStage.scrollIntoView({ behavior: 'smooth', block: 'center' });
            return;
        }
        if (!state.selectedProduct) {
            notify('Please select a product from the catalogue first.', 'fa-shirt');
            if (dom.catalogSection) dom.catalogSection.scrollIntoView({ behavior: 'smooth', block: 'start' });
            return;
        }

        const btn = dom.btnGeneratePhoto;
        if (btn) {
            btn.disabled = true;
            btn.innerHTML = '<i class="fa-solid fa-spinner fa-spin"></i> Generating…';
        }

        try {
            const [userImg, productImg] = await Promise.all([
                loadImageElement(state.selectedPhotoDataUrl),
                loadImageElement(state.selectedProduct.image || 'images/gown.jpg')
            ]);

            const canvas = document.createElement('canvas');
            canvas.width = 1080;
            canvas.height = 760;
            const ctx = canvas.getContext('2d');

            // Cream & Royal background
            ctx.fillStyle = '#F5F1EC';
            ctx.fillRect(0, 0, canvas.width, canvas.height);

            // Top Royal Header Bar
            ctx.fillStyle = '#1A1A1A';
            ctx.fillRect(0, 0, canvas.width, 84);
            ctx.fillStyle = '#C9A96E';
            ctx.fillRect(0, 84, canvas.width, 3);

            ctx.fillStyle = '#FFFFFF';
            ctx.font = 'italic 600 30px Georgia, serif';
            ctx.fillText('Wardrobe Muse', 40, 52);

            ctx.fillStyle = '#E8B4B8';
            ctx.font = '500 16px sans-serif';
            ctx.textAlign = 'right';
            ctx.fillText('VIRTUAL TRY-ON LOOK PREVIEW', canvas.width - 40, 50);
            ctx.textAlign = 'left';

            // Frame positions
            const pad = 40;
            const gap = 32;
            const cardW = (canvas.width - pad * 2 - gap) / 2;
            const cardY = 114;
            const cardH = 510;

            // Left Frame: User Photo
            ctx.fillStyle = '#1A1A1A';
            ctx.fillRect(pad - 3, cardY - 3, cardW + 6, cardH + 6);
            drawImageCover(ctx, userImg, pad, cardY, cardW, cardH);

            ctx.fillStyle = 'rgba(26, 26, 26, 0.82)';
            ctx.fillRect(pad + 14, cardY + 14, 140, 34);
            ctx.fillStyle = '#E8B4B8';
            ctx.font = '600 14px sans-serif';
            ctx.fillText('YOUR PHOTO', pad + 32, cardY + 36);

            // Right Frame: Selected Product
            const rightX = pad + cardW + gap;
            ctx.fillStyle = '#C9A96E';
            ctx.fillRect(rightX - 3, cardY - 3, cardW + 6, cardH + 6);
            drawImageCover(ctx, productImg, rightX, cardY, cardW, cardH);

            ctx.fillStyle = 'rgba(26, 26, 26, 0.82)';
            ctx.fillRect(rightX + 14, cardY + 14, 176, 34);
            ctx.fillStyle = '#C9A96E';
            ctx.font = '600 14px sans-serif';
            ctx.fillText('SELECTED OUTFIT', rightX + 30, cardY + 36);

            // Bottom Product Details Footer
            const footerY = 648;
            ctx.fillStyle = '#FFFFFF';
            ctx.fillRect(pad, footerY, canvas.width - pad * 2, 86);
            ctx.strokeStyle = '#C9A96E';
            ctx.lineWidth = 2;
            ctx.strokeRect(pad, footerY, canvas.width - pad * 2, 86);

            ctx.fillStyle = '#1A1A1A';
            ctx.font = '600 24px Georgia, serif';
            ctx.fillText(state.selectedProduct.name || 'Boutique Outfit', pad + 24, footerY + 38);

            ctx.fillStyle = '#79354F';
            ctx.font = '500 15px sans-serif';
            const subline = `${formatCategoryLabel(state.selectedProduct.category)} · ${state.selectedProduct.brand || 'Wardrobe Muse'}`;
            ctx.fillText(subline, pad + 24, footerY + 66);

            ctx.fillStyle = '#6B1F3C';
            ctx.font = '700 28px sans-serif';
            ctx.textAlign = 'right';
            ctx.fillText(formatPrice(state.selectedProduct.price), canvas.width - pad - 24, footerY + 54);
            ctx.textAlign = 'left';

            const dataUrl = canvas.toDataURL('image/jpeg', 0.92);
            state.generatedPhotoDataUrl = dataUrl;

            if (dom.generatedPhotoImg) {
                dom.generatedPhotoImg.src = dataUrl;
            }
            if (dom.generatedPhotoTitle) {
                dom.generatedPhotoTitle.textContent = `Look Preview: ${state.selectedProduct.name}`;
            }
            if (dom.generatedPhotoCard) {
                dom.generatedPhotoCard.classList.add('active');
                dom.generatedPhotoCard.scrollIntoView({ behavior: 'smooth', block: 'center' });
            }
            notify('Look preview photo generated locally!', 'fa-circle-check');
        } catch (err) {
            showPhotoError('Preview Generation Failed', 'Could not combine the selected images locally. Please try again.');
            notify('Could not generate preview photo.', 'fa-triangle-exclamation');
        } finally {
            if (btn) {
                btn.disabled = false;
                btn.innerHTML = '<i class="fa-solid fa-wand-magic-sparkles"></i> Generate Photo';
            }
        }
    }

    function downloadGeneratedPhoto() {
        if (!state.generatedPhotoDataUrl) return;
        const a = document.createElement('a');
        a.href = state.generatedPhotoDataUrl;
        const pid = state.selectedProduct ? state.selectedProduct.id : 'look';
        a.download = `wardrobe_muse_preview_${pid}.jpg`;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
        notify('Downloading your preview photo…', 'fa-download');
    }

    function resetStudio() {
        removeSelectedPhoto(true);
        if (dom.catalogSearchInput) dom.catalogSearchInput.value = '';
        state.searchQuery = '';
        state.activeFilter = 'all';
        if (dom.catalogFilterBar) {
            dom.catalogFilterBar.querySelectorAll('.fr-filter-pill').forEach((btn) => {
                btn.classList.toggle('active', btn.getAttribute('data-filter') === 'all');
            });
        }
        renderCatalogueGrid();
        notify('Preview reset.', 'fa-rotate-left');
    }

    // =========================================================================
    // 5. EVENT BINDINGS & CAMERA CLEANUP
    // =========================================================================

    function bindEvents() {
        if (dom.btnUploadPhoto) dom.btnUploadPhoto.addEventListener('click', triggerGalleryPicker);
        if (dom.galleryPhotoInput) dom.galleryPhotoInput.addEventListener('change', handleGalleryFileSelected);

        if (dom.btnTakeSelfie) dom.btnTakeSelfie.addEventListener('click', startSelfieCamera);
        if (dom.btnCaptureSelfie) dom.btnCaptureSelfie.addEventListener('click', captureSelfieFrame);
        if (dom.btnCloseCamera) dom.btnCloseCamera.addEventListener('click', closeCameraFlow);
        if (dom.btnRetakeSelfie) dom.btnRetakeSelfie.addEventListener('click', retakeSelfie);
        if (dom.btnUseCapturedPhoto) dom.btnUseCapturedPhoto.addEventListener('click', confirmCapturedSelfie);
        if (dom.btnCancelCapture) dom.btnCancelCapture.addEventListener('click', closeCameraFlow);

        if (dom.btnChangePhoto) dom.btnChangePhoto.addEventListener('click', triggerGalleryPicker);
        if (dom.btnRetakeFromPreview) dom.btnRetakeFromPreview.addEventListener('click', startSelfieCamera);
        if (dom.btnRemovePhoto) dom.btnRemovePhoto.addEventListener('click', () => removeSelectedPhoto(false));

        if (dom.btnScrollToCatalog) {
            dom.btnScrollToCatalog.addEventListener('click', () => {
                if (dom.catalogSection) dom.catalogSection.scrollIntoView({ behavior: 'smooth', block: 'start' });
            });
        }
        if (dom.btnResetStudio) dom.btnResetStudio.addEventListener('click', resetStudio);
        if (dom.btnGeneratePhoto) dom.btnGeneratePhoto.addEventListener('click', generateLocalPreviewPhoto);
        if (dom.btnDownloadGenerated) dom.btnDownloadGenerated.addEventListener('click', downloadGeneratedPhoto);
        if (dom.btnClearGenerated) dom.btnClearGenerated.addEventListener('click', clearGeneratedPhoto);
        if (dom.btnAddSelectedToBag) {
            dom.btnAddSelectedToBag.addEventListener('click', () => {
                if (!state.selectedProduct) return;
                if (typeof window.addToCart === 'function') {
                    window.addToCart(state.selectedProduct.id);
                } else {
                    notify(`Added "${state.selectedProduct.name}" to bag.`, 'fa-bag-shopping');
                }
            });
        }

        if (dom.catalogFilterBar) {
            dom.catalogFilterBar.querySelectorAll('.fr-filter-pill').forEach((pill) => {
                pill.addEventListener('click', () => {
                    state.activeFilter = pill.getAttribute('data-filter') || 'all';
                    dom.catalogFilterBar.querySelectorAll('.fr-filter-pill').forEach((p) => {
                        p.classList.toggle('active', p === pill);
                    });
                    renderCatalogueGrid();
                });
            });
        }
        if (dom.catalogSearchInput) {
            dom.catalogSearchInput.addEventListener('input', (e) => {
                state.searchQuery = e.target.value || '';
                renderCatalogueGrid();
            });
        }

        window.addEventListener('pagehide', () => stopCameraStream(false));
        window.addEventListener('beforeunload', () => stopCameraStream(false));
        document.addEventListener('visibilitychange', () => {
            if (document.hidden && state.cameraStream) {
                stopCameraStream(true);
            }
        });
    }

    document.addEventListener('DOMContentLoaded', () => {
        cacheDom();
        bindEvents();

        const params = new URLSearchParams(window.location.search);
        const preferredProductId = params.get('productId');
        loadCatalogue(preferredProductId);
    });
})();
