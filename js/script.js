/* =====================================================
        Wardrobe Muse — Smart Local Fashion Marketplace
   Comprehensive Core Engine & Interactive JavaScript
   ===================================================== */

'use strict';

// =====================================================
// 1. CENTRALIZED DATA REPOSITORY (CATALOG, STORES, PARTNERS)
// =====================================================

const WM_CATALOG = [
    {
        id: 1,
        name: "Black Evening Gown",
        brand: "Velvet Silk Boutique",
        category: "gown",
        style: "Party Wear / Glam",
        color: "Wine & Burgundy",
        price: 1499,
        oldPrice: 1999,
        discount: "25% OFF",
        rating: 4.9,
        reviewsCount: 128,
        description: "Crafted from liquid-silk satin fabric, this evening dress combines modern glamour with timeless drape. Perfect for galas, festive events, and special evenings.",
        images: ["images/gown.jpg", "images/dress.jpg"],
        sizes: ["XS", "S", "M", "L", "XL"],
        stores: [1, 2],
        stock: { 1: 5, 2: 3, 3: 0 },
        isExpress: true,
        collection: "best",
        badge: "BEST SELLER"
    },
    {
        id: 2,
        name: "Tailored Royal Velvet Blazer",
        brand: "Muse Studio",
        category: "kurti",
        style: "Power & Chic",
        color: "Rich Black",
        price: 1899,
        oldPrice: 2400,
        discount: "20% OFF",
        rating: 4.8,
        reviewsCount: 94,
        description: "Structured double-breasted velvet blazer with brushed gold buttons. Exudes confidence, power, and chic modern style for both boardroom and dinner.",
        images: ["images/tops.jpg", "images/style1-01.jpg", "images/style1-02.jpg"],
        sizes: ["S", "M", "L", "XL"],
        stores: [1, 3],
        stock: { 1: 4, 2: 0, 3: 6 },
        isExpress: true,
        collection: "new",
        badge: "NEW ARRIVAL"
    },
    {
        id: 3,
        name: "Red Anarkali Suit",
        brand: "Heritage Boutique",
        category: "anarkali",
        style: "Traditional & Royal",
        color: "Dusty Rose & Gold",
        price: 2799,
        oldPrice: 3500,
        discount: "20% OFF",
        rating: 5.0,
        reviewsCount: 156,
        description: "Handcrafted pure silk ethnic gown with intricate zardozi embroidery along the neckline and hem. Designed for weddings, festive occasions, and special gatherings.",
        images: ["images/anarkali.jpg", "images/look3-01.jpg", "images/look3-02.jpg"],
        sizes: ["XS", "S", "M", "L", "XL", "XXL"],
        stores: [1, 2, 3],
        stock: { 1: 3, 2: 2, 3: 4 },
        isExpress: true,
        collection: "best",
        badge: "FESTIVE EDIT"
    },
    {
        id: 4,
        name: "Classic Silk Saree",
        brand: "Muse Studio",
        category: "saree",
        style: "Boho & Relaxed",
        color: "Blush Rose",
        price: 1199,
        oldPrice: 1600,
        discount: "25% OFF",
        rating: 4.7,
        reviewsCount: 68,
        description: "Breezy chiffon pleated midi skirt with subtle botanical gold foil print. Flows effortlessly with every step for weekend brunches and spring escapes.",
        images: ["images/saree.jpg", "images/summer-01.jpg"],
        sizes: ["XS", "S", "M", "L"],
        stores: [2, 3],
        stock: { 1: 0, 2: 7, 3: 2 },
        isExpress: true,
        collection: "new",
        badge: "SPRING EDIT"
    },
    {
        id: 5,
        name: "Denim Jeans",
        brand: "Wardrobe Muse Denim",
        category: "jeans",
        style: "Casual Chic",
        color: "Classic Indigo",
        price: 999,
        oldPrice: 1399,
        discount: "28% OFF",
        rating: 4.8,
        reviewsCount: 210,
        description: "Premium stretch-cotton denim crafted to sculpt and contour naturally. Features contrast stitching and comfortable all-day wear.",
        images: ["images/jeans.jpg", "images/coord.jpg"],
        sizes: ["26", "28", "30", "32", "34"],
        stores: [1, 2],
        stock: { 1: 8, 2: 5, 3: 0 },
        isExpress: true,
        collection: "best",
        badge: "BEST FIT"
    },
    {
        id: 6,
        name: "Golden Starlight Party Mini Dress",
        brand: "Aura Studio",
        category: "party",
        style: "Bold & Glam",
        color: "Champagne Gold",
        price: 2199,
        oldPrice: 2800,
        discount: "22% OFF",
        rating: 4.9,
        reviewsCount: 142,
        description: "Dazzling sequined mini dress with cowl back detailing. Shimmers under any light for cocktails, birthday parties, and festive celebrations.",
        images: ["images/new2-01.jpg", "images/new2-02.jpg", "images/new2-03.jpg"],
        sizes: ["XS", "S", "M", "L"],
        stores: [1, 2, 3],
        stock: { 1: 4, 2: 3, 3: 2 },
        isExpress: true,
        collection: "limited",
        badge: "LIMITED EDITION"
    },
    {
        id: 7,
        name: "Handcrafted Leather Handbag",
        brand: "Muse Leatherworks",
        category: "accessories",
        style: "Artisanal Craft",
        color: "Caramel Tan",
        price: 2499,
        oldPrice: 3200,
        discount: "22% OFF",
        rating: 5.0,
        reviewsCount: 88,
        description: "Full-grain calfskin leather bag with custom brass hardware. Handcrafted by local artisans. Includes detachable crossbody strap and dust protective pouch.",
        images: ["images/category-bags-01.jpg", "images/category-bags-02.jpg", "images/category-bags-03.jpg"],
        sizes: ["One Size"],
        stores: [1, 3],
        stock: { 1: 3, 2: 0, 3: 4 },
        isExpress: true,
        collection: "best",
        badge: "ICONIC"
    },
    {
        id: 8,
        name: "Pink Kurti",
        brand: "Wardrobe Muse",
        category: "kurti",
        style: "Classic & Elegant",
        color: "Soft Ivory",
        price: 1399,
        oldPrice: 1800,
        discount: "23% OFF",
        rating: 4.8,
        reviewsCount: 76,
        description: "Delicate sheer silk organza wrap top with tie-sash and balloon cuffs. Pairs effortlessly with tailored trousers or denim skirts.",
        images: ["images/kurti.jpg", "images/tops-01.jpg"],
        sizes: ["XS", "S", "M", "L"],
        stores: [1, 2],
        stock: { 1: 6, 2: 4, 3: 0 },
        isExpress: true,
        collection: "new",
        badge: "NEW"
    },
    {
        id: 9,
        name: "Cashmere Trench Coat",
        brand: "Westside Chic Boutique",
        category: "casual",
        style: "Modern Minimalist",
        color: "Camel Beige",
        price: 3299,
        oldPrice: 4200,
        discount: "22% OFF",
        rating: 4.9,
        reviewsCount: 110,
        description: "Finely woven wool trench coat with tailored storm flaps, waist tie, and horn buttons. Unrivaled warmth and silhouette refinement.",
        images: ["images/coat.jpg", "images/winter-01.jpg", "images/winter-02.jpg"],
        sizes: ["S", "M", "L", "XL"],
        stores: [2, 3],
        stock: { 1: 0, 2: 3, 3: 5 },
        isExpress: false,
        collection: "winter",
        badge: "WINTER EDIT"
    },
    {
        id: 10,
        name: "Gilded Crystal Drop Earrings",
        brand: "Aura Jewels",
        category: "accessories",
        style: "Classic & Elegant",
        color: "Gold & Crystal",
        price: 899,
        oldPrice: 1200,
        discount: "25% OFF",
        rating: 4.9,
        reviewsCount: 65,
        description: "Handcrafted 18k gold vermeil chandelier earrings encrusted with faceted cubic zirconia stones. Hypoallergenic and ultra-lightweight.",
        images: ["images/best3-01.jpg", "images/best3-02.jpg", "images/best3-03.jpg"],
        sizes: ["One Size"],
        stores: [1, 2, 3],
        stock: { 1: 12, 2: 8, 3: 15 },
        isExpress: true,
        collection: "best",
        badge: "JEWEL"
    },
    {
        id: 11,
        name: "Satin Slip Dress with Cowl Neck",
        brand: "Muse Essentials",
        category: "casual",
        style: "Effortless Chic",
        color: "Emerald Green",
        price: 1299,
        oldPrice: 1750,
        discount: "26% OFF",
        rating: 4.7,
        reviewsCount: 82,
        description: "Ultra-silky lightweight cowl-neck slip dress with adjustable spaghetti straps. Wear solo for dinners or layered over a knit turtleneck.",
        images: ["images/summer-01.jpg", "images/summer-02.jpg", "images/summer-03.jpg"],
        sizes: ["XS", "S", "M", "L"],
        stores: [1, 2],
        stock: { 1: 5, 2: 3, 3: 0 },
        isExpress: true,
        collection: "summer",
        badge: "SUMMER EDIT"
    },
    {
        id: 12,
        name: "Sculpted Stiletto Heels",
        brand: "Muse Studio Footwear",
        category: "accessories",
        style: "Glam & Chic",
        color: "Metallic Gold",
        price: 1699,
        oldPrice: 2200,
        discount: "23% OFF",
        rating: 4.8,
        reviewsCount: 95,
        description: "Pointed-toe stiletto pumps with padded memory-foam insole and sleek architectural heel. The perfect companion for evening dresses and chic suits.",
        images: ["images/category-shoes-01.jpg", "images/category-shoes-02.jpg"],
        sizes: ["36", "37", "38", "39", "40"],
        stores: [1, 3],
        stock: { 1: 4, 2: 0, 3: 3 },
        isExpress: true,
        collection: "best",
        badge: "BEST SELLER"
    }
];

const WM_STORES = [
    {
        id: 1,
        name: "Velvet Silk Boutique — Downtown",
        address: "12 Fashion Boulevard, Downtown Core",
        city: "Mumbai",
        pincode: "400001",
        phone: "+91 98201 12345",
        distanceKm: 1.8,
        status: "Open Now",
        prepTimeMins: 8,
        expressAvailable: true
    },
    {
        id: 2,
        name: "Muse Studio — Midtown",
        address: "45 Galleria Avenue, High Street Mall",
        city: "Mumbai",
        pincode: "400013",
        phone: "+91 98202 67890",
        distanceKm: 3.2,
        status: "Open Now",
        prepTimeMins: 10,
        expressAvailable: true
    },
    {
        id: 3,
        name: "Westside Chic Boutique",
        address: "88 Ocean Drive, West Promenade",
        city: "Mumbai",
        pincode: "400050",
        phone: "+91 98203 11223",
        distanceKm: 4.5,
        status: "Open Now",
        prepTimeMins: 12,
        expressAvailable: true
    }
];

const WM_PARTNERS = [
    { id: 101, name: "Alex Reynolds", phone: "+91 98765 43210", vehicle: "EV Scooter", rating: 4.9, available: true },
    { id: 102, name: "Maya Chen", phone: "+91 98765 43211", vehicle: "Express E-Bike", rating: 4.8, available: true },
    { id: 103, name: "David Kumar", phone: "+91 98765 43212", vehicle: "Fast Delivery Moto", rating: 5.0, available: true }
];

// =====================================================
// 2. PAGE LOADER & BASIC UI INITIALIZATION
// =====================================================

window.addEventListener('load', () => {
    setTimeout(() => {
        const loader = document.getElementById('pageLoader');
        if (loader) loader.classList.add('hidden');
    }, 600);
});

// Mobile Hamburger Menu
const hamburger = document.getElementById('hamburger');
const navbar = document.getElementById('navbar') || document.querySelector('.navbar');

if (hamburger && navbar) {
    hamburger.addEventListener('click', () => {
        navbar.classList.toggle('open');
        const icon = hamburger.querySelector('i');
        if (icon) {
            icon.className = navbar.classList.contains('open') ? 'fa-solid fa-xmark' : 'fa-solid fa-bars';
        }
    });

    navbar.querySelectorAll('a').forEach(link => {
        link.addEventListener('click', () => {
            navbar.classList.remove('open');
            const icon = hamburger.querySelector('i');
            if (icon) icon.className = 'fa-solid fa-bars';
        });
    });
}

// Active Nav Link Matcher
const currentPage = window.location.pathname.split('/').pop() || 'index.html';
document.querySelectorAll('.navbar ul li a').forEach(link => {
    const href = link.getAttribute('href');
    if (href && (href === currentPage || (currentPage === '' && href === 'index.html'))) {
        link.classList.add('active');
    }
});

// Scroll to Top
const scrollTopBtn = document.getElementById('scrollTop');
if (scrollTopBtn) {
    window.addEventListener('scroll', () => {
        scrollTopBtn.classList.toggle('show', window.scrollY > 400);
    });
    scrollTopBtn.addEventListener('click', () => {
        window.scrollTo({ top: 0, behavior: 'smooth' });
    });
}

// Scroll Reveal
function initReveal() {
    const reveals = document.querySelectorAll('.reveal');
    const observer = new IntersectionObserver((entries) => {
        entries.forEach((entry, i) => {
            if (entry.isIntersecting) {
                setTimeout(() => entry.target.classList.add('visible'), i * 60);
                observer.unobserve(entry.target);
            }
        });
    }, { threshold: 0.1 });
    reveals.forEach(el => observer.observe(el));
}

// Global Toast
function showToast(message, icon = 'fa-check-circle') {
    let toast = document.getElementById('wmToast');
    if (!toast) {
        toast = document.createElement('div');
        toast.id = 'wmToast';
        toast.className = 'toast';
        document.body.appendChild(toast);
    }
    toast.innerHTML = `<i class="fa-solid ${icon}" style="color:var(--gold)"></i> <span>${message}</span>`;
    toast.classList.add('show');
    clearTimeout(toast._timeout);
    toast._timeout = setTimeout(() => toast.classList.remove('show'), 3200);
}

// Header Search Box live redirect
const headerSearchInput = document.getElementById('headerSearch') || document.querySelector('.search-box input');
if (headerSearchInput) {
    headerSearchInput.addEventListener('keydown', (e) => {
        if (e.key === 'Enter' && headerSearchInput.value.trim()) {
            window.location.href = `products.html?q=${encodeURIComponent(headerSearchInput.value.trim())}`;
        }
    });
}

// =====================================================
// 3. CART SYSTEM (LOCALSTORAGE & HYPERLOCAL STORE INFO)
// =====================================================

function getCart() {
    try {
        return JSON.parse(localStorage.getItem('wmCart') || '[]');
    } catch (e) {
        return [];
    }
}

function saveCart(cart) {
    localStorage.setItem('wmCart', JSON.stringify(cart));
    updateCartBadge();
    if (document.getElementById('cartItemsContainer')) renderCartPage();
    if (document.getElementById('checkoutOrderItemsContainer')) renderCheckoutPage();
}

function updateCartBadge() {
    const cart = getCart();
    const total = cart.reduce((sum, item) => sum + (item.qty || 1), 0);
    document.querySelectorAll('.cart-count').forEach(el => {
        el.textContent = total;
        el.style.display = total > 0 ? 'flex' : 'none';
    });
}

function addToCart(productId, size = 'M', color = '', storeId = 1) {
    const product = typeof productId === 'object' ? productId : WM_CATALOG.find(p => p.id === Number(productId)) || WM_CATALOG[0];
    const store = WM_STORES.find(s => s.id === Number(storeId)) || WM_STORES[0];

    const cart = getCart();
    const itemSize = size || (product.sizes ? product.sizes[0] : 'M');
    const existing = cart.find(i => i.id === product.id && i.size === itemSize && i.storeId === store.id);

    if (existing) {
        existing.qty += 1;
    } else {
        cart.push({
            id: product.id,
            name: product.name,
            price: product.price,
            oldPrice: product.oldPrice || null,
            discount: product.discount || '',
            image: product.images ? product.images[0] : 'images/gown.jpg',
            size: itemSize,
            color: color || product.color || 'Classic',
            storeId: store.id,
            storeName: store.name,
            isExpress: product.isExpress,
            qty: 1
        });
    }

    saveCart(cart);
    showToast(`"${product.name}" (${itemSize}) added to shopping bag 🛍️`, 'fa-bag-shopping');
    if (typeof WM_API !== 'undefined' && WM_API.syncCartAdd) {
        WM_API.syncCartAdd({ id: product.id, size: itemSize, color: color || product.color || 'Classic', storeId: store.id, qty: 1 });
    }
}

function updateCartQty(index, delta) {
    const cart = getCart();
    if (cart[index]) {
        cart[index].qty += delta;
        if (cart[index].qty <= 0) {
            cart.splice(index, 1);
            showToast('Item removed from cart', 'fa-trash-can');
        }
        saveCart(cart);
    }
}

function removeCartItem(index) {
    const cart = getCart();
    if (cart[index]) {
        showToast(`"${cart[index].name}" removed from cart`, 'fa-trash-can');
        cart.splice(index, 1);
        saveCart(cart);
    }
}

function getOrderTotals() {
    const cart = getCart();
    if (!Array.isArray(cart) || cart.length === 0) {
        return {
            subtotal: 0,
            productSavings: 0,
            discount: 0,
            deliveryCharges: 0,
            total: 0,
            totalItems: 0,
            promoCode: '',
            isApplied: false
        };
    }

    let subtotal = 0;
    let productSavings = 0;
    let totalItems = 0;

    cart.forEach(item => {
        const qty = Number(item.qty || 1);
        const unitPrice = Number(item.price || 0);
        const catalogMatch = WM_CATALOG.find(p => p.id === Number(item.id));
        const oldPrice = Number(item.oldPrice || (catalogMatch ? catalogMatch.oldPrice : 0) || 0);

        subtotal += unitPrice * qty;
        totalItems += qty;
        if (oldPrice > unitPrice) {
            productSavings += (oldPrice - unitPrice) * qty;
        }
    });

    subtotal = Math.round(subtotal * 100) / 100;
    productSavings = Math.round(productSavings * 100) / 100;

    const storedCode = (localStorage.getItem('wmPromo') || '').trim().toUpperCase();
    const isApplied = storedCode === 'MUSE10';
    const discount = isApplied ? Math.round((subtotal * 0.10) * 100) / 100 : 0;
    const deliveryCharges = subtotal >= 999 ? 0 : 50;
    const total = Math.max(0, Math.round((subtotal - discount + deliveryCharges) * 100) / 100);

    return {
        subtotal,
        productSavings,
        discount,
        deliveryCharges,
        total,
        totalItems,
        promoCode: isApplied ? storedCode : '',
        isApplied
    };
}

function toggleCouponButtons(isApplied) {
    const applyBtn = document.getElementById('applyCouponBtn');
    const removeBtn = document.getElementById('removeCouponBtn');
    const input = document.getElementById('promoCodeInput');

    if (applyBtn) {
        applyBtn.style.display = isApplied ? 'none' : 'inline-flex';
    }
    if (removeBtn) {
        removeBtn.style.display = isApplied ? 'inline-flex' : 'none';
    }
    if (input) {
        if (isApplied) {
            const activeCode = (localStorage.getItem('wmPromo') || 'MUSE10').trim().toUpperCase();
            input.value = activeCode;
            input.readOnly = true;
        } else {
            input.readOnly = false;
        }
    }
}

function applyPromoCode() {
    const input = document.getElementById('promoCodeInput');
    const promoMsg = document.getElementById('promoMessage');
    const val = (input?.value || '').trim().toUpperCase();
    const cart = getCart();

    if (!cart || cart.length === 0) {
        if (promoMsg) {
            promoMsg.textContent = 'Add items to your shopping bag before applying a coupon.';
            promoMsg.style.color = '#c92a2a';
        }
        toggleCouponButtons(false);
        showToast('Your shopping bag is empty. Add items first.', 'fa-circle-exclamation');
        return;
    }

    if (!val) {
        if (promoMsg && (localStorage.getItem('wmPromo') || '').trim().toUpperCase() !== 'MUSE10') {
            promoMsg.textContent = 'Please enter a valid coupon code (e.g. MUSE10).';
            promoMsg.style.color = '#c92a2a';
        }
        showToast('Please enter a valid promo code', 'fa-circle-exclamation');
        return;
    }

    if (val === 'MUSE10') {
        localStorage.setItem('wmPromo', 'MUSE10');
        if (document.getElementById('cartItemsContainer')) renderCartPage();
        if (document.getElementById('checkoutOrderItemsContainer')) renderCheckoutPage();
        toggleCouponButtons(true);
        if (promoMsg) {
            promoMsg.textContent = '✓ Code MUSE10 Applied: 10% Discount';
            promoMsg.style.color = 'var(--express-green)';
        }
        showToast('Promo code MUSE10 applied! 10% discount 💎', 'fa-gem');
    } else {
        if (promoMsg) {
            promoMsg.textContent = 'Invalid coupon code. Use MUSE10 for 10% off.';
            promoMsg.style.color = '#c92a2a';
        }
        showToast('Invalid promo code. Use MUSE10 for 10% off', 'fa-circle-exclamation');
    }
}

function removeCoupon() {
    localStorage.removeItem('wmPromo');

    const input = document.getElementById('promoCodeInput');
    if (input) {
        input.value = '';
        input.readOnly = false;
    }

    if (document.getElementById('cartItemsContainer')) renderCartPage();
    if (document.getElementById('checkoutOrderItemsContainer')) renderCheckoutPage();

    toggleCouponButtons(false);

    const promoMsg = document.getElementById('promoMessage');
    if (promoMsg) {
        promoMsg.textContent = 'Coupon removed.';
        promoMsg.style.color = 'var(--text-light)';
    }

    showToast('Coupon removed successfully.', 'fa-tag');
}

function renderCartPage() {
    const container = document.getElementById('cartItemsContainer');
    if (!container) return;

    const cart = getCart();
    if (cart.length === 0) {
        container.innerHTML = `
            <div style="text-align:center;padding:60px 20px;background:var(--white);border-radius:var(--radius-md);border:1px dashed var(--border-gold)">
                <i class="fa-solid fa-bag-shopping" style="font-size:52px;color:var(--gold);margin-bottom:16px"></i>
                <h3 style="font-size:24px;color:var(--rich-black);margin-bottom:8px">Your Shopping Bag is Empty</h3>
                <p style="color:var(--text-light);font-size:14.5px;margin-bottom:24px">Explore women's fashion from local boutiques and find your perfect fit.</p>
                <a href="products.html" class="btn btn-gold" style="padding:12px 28px">Explore Collection</a>
            </div>
        `;
        if (document.getElementById('summarySubtotalLabel')) document.getElementById('summarySubtotalLabel').textContent = 'Subtotal (0 items)';
        if (document.getElementById('cartSubtotalAmount')) document.getElementById('cartSubtotalAmount').textContent = '₹0';
        if (document.getElementById('cartDiscountAmount')) document.getElementById('cartDiscountAmount').textContent = '- ₹0';
        if (document.getElementById('cartTotalAmount')) document.getElementById('cartTotalAmount').textContent = '₹0';
        const promoMsg = document.getElementById('promoMessage');
        if (promoMsg) promoMsg.textContent = '';
        const promoInput = document.getElementById('promoCodeInput');
        if (promoInput) {
            promoInput.value = '';
            promoInput.readOnly = false;
        }
        toggleCouponButtons(false);
        const checkoutBtn = document.getElementById('checkoutBtn');
        if (checkoutBtn) {
            checkoutBtn.style.pointerEvents = 'none';
            checkoutBtn.style.opacity = '0.5';
            checkoutBtn.setAttribute('aria-disabled', 'true');
        }
        return;
    }

    const checkoutBtn = document.getElementById('checkoutBtn');
    if (checkoutBtn) {
        checkoutBtn.style.pointerEvents = 'auto';
        checkoutBtn.style.opacity = '1';
        checkoutBtn.removeAttribute('aria-disabled');
    }

    let html = '';
    let subtotal = 0;
    let totalItems = 0;
    let allExpress = true;

    cart.forEach((item, index) => {
        const itemTotal = item.price * item.qty;
        subtotal += itemTotal;
        totalItems += item.qty;
        if (!item.isExpress) allExpress = false;

        html += `
            <div class="cart-item-card reveal visible">
                <img src="${item.image}" alt="${item.name}">
                <div style="flex:1">
                    <div style="display:flex;justify-content:space-between;align-items:flex-start;flex-wrap:wrap;gap:8px">
                        <div>
                            <h3 style="font-size:18px;margin-bottom:4px;color:var(--rich-black)">${item.name}</h3>
                            <p style="color:var(--text-light);font-size:13px;margin-bottom:6px">
                                Size: <strong>${item.size}</strong> &nbsp;·&nbsp; Color: <strong>${item.color || 'Classic'}</strong>
                            </p>
                            <div style="display:inline-flex;align-items:center;gap:6px;font-size:11.5px;color:var(--text-mid);background:var(--soft-ivory);padding:3px 10px;border-radius:var(--radius-sm);margin-bottom:10px">
                                <i class="fa-solid fa-store" style="color:var(--wine)"></i> Fulfilling from: <strong>${item.storeName || 'Downtown Boutique'}</strong>
                            </div>
                        </div>
                        <span class="badge ${item.isExpress ? 'badge-express' : 'badge-store'}">
                            ${item.isExpress ? '⚡ 20-Min Target' : '📦 Standard 1-2 Days'}
                        </span>
                    </div>

                    <div style="display:flex;justify-content:space-between;align-items:center;margin-top:8px">
                        <div class="quantity-box" style="display:inline-flex;align-items:center;border:1px solid var(--border-gold);border-radius:var(--radius-sm);overflow:hidden;background:var(--white)">
                            <button onclick="updateCartQty(${index}, -1)" style="padding:6px 12px;background:var(--soft-ivory);border:none;font-weight:bold;font-size:15px">−</button>
                            <span style="width:36px;text-align:center;font-weight:600;font-size:13.5px">${item.qty}</span>
                            <button onclick="updateCartQty(${index}, 1)" style="padding:6px 12px;background:var(--soft-ivory);border:none;font-weight:bold;font-size:15px">+</button>
                        </div>
                        <div style="text-align:right">
                            <span style="font-weight:700;font-size:18px;color:var(--wine);font-family:var(--font-body)">₹${itemTotal.toLocaleString('en-IN')}</span>
                            <button class="remove-btn" onclick="removeCartItem(${index})" title="Remove Item" style="background:none;border:none;color:var(--text-light);cursor:pointer;font-size:15px;margin-left:14px">
                                <i class="fa-solid fa-trash-can"></i>
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        `;
    });

    container.innerHTML = html;

    // Promo calculation via single source of truth
    const totals = getOrderTotals();

    if (document.getElementById('summarySubtotalLabel')) document.getElementById('summarySubtotalLabel').textContent = `Subtotal (${totals.totalItems} items)`;
    if (document.getElementById('cartSubtotalAmount')) document.getElementById('cartSubtotalAmount').textContent = `₹${totals.subtotal.toLocaleString('en-IN')}`;
    if (document.getElementById('cartDiscountAmount')) document.getElementById('cartDiscountAmount').textContent = `- ₹${totals.discount.toLocaleString('en-IN')}`;
    if (document.getElementById('cartDeliveryAmount')) {
        document.getElementById('cartDeliveryAmount').textContent = totals.deliveryCharges === 0 ? 'FREE' : `₹${totals.deliveryCharges}`;
    }
    if (document.getElementById('cartTotalAmount')) document.getElementById('cartTotalAmount').textContent = `₹${totals.total.toLocaleString('en-IN')}`;

    const promoMsg = document.getElementById('promoMessage');
    if (promoMsg) {
        if (totals.isApplied) {
            promoMsg.textContent = '✓ Code MUSE10 Applied: 10% Discount';
            promoMsg.style.color = 'var(--express-green)';
        } else {
            promoMsg.textContent = '';
        }
    }
    toggleCouponButtons(totals.isApplied);
}

// =====================================================
// 4. WISHLIST SYSTEM (LOCALSTORAGE)
// =====================================================

function getWishlist() {
    try {
        return JSON.parse(localStorage.getItem('wmWishlist') || '[]');
    } catch (e) {
        return [];
    }
}

function saveWishlist(wishlist) {
    localStorage.setItem('wmWishlist', JSON.stringify(wishlist));
    updateWishlistBadge();
    if (document.getElementById('wishlistGridContainer')) renderWishlistPage();
}

function updateWishlistBadge() {
    const list = getWishlist();
    document.querySelectorAll('.wishlist-count').forEach(el => {
        el.textContent = list.length;
        el.style.display = list.length > 0 ? 'flex' : 'none';
    });
}

function isInWishlist(productId) {
    const list = getWishlist();
    return list.some(item => item.id === Number(productId));
}

function toggleWishlist(productId, btnElement = null) {
    const product = WM_CATALOG.find(p => p.id === Number(productId)) || WM_CATALOG[0];
    let list = getWishlist();
    const index = list.findIndex(item => item.id === product.id);

    if (index > -1) {
        list.splice(index, 1);
        showToast(`"${product.name}" removed from wishlist`, 'fa-heart');
        if (btnElement) btnElement.classList.remove('active');
    } else {
        list.push({
            id: product.id,
            name: product.name,
            price: product.price,
            oldPrice: product.oldPrice,
            image: product.images ? product.images[0] : 'images/gown.jpg',
            category: product.category,
            sizes: product.sizes || ["M"]
        });
        showToast(`"${product.name}" saved to wishlist ❤️`, 'fa-heart');
        if (btnElement) btnElement.classList.add('active');
    }

    saveWishlist(list);
    syncWishlistButtons();
    if (typeof WM_API !== 'undefined' && WM_API.syncWishlistToggle) {
        WM_API.syncWishlistToggle(product.id);
    }
}

function syncWishlistButtons() {
    document.querySelectorAll('.wishlist-icon-btn').forEach(btn => {
        const id = btn.dataset.productId;
        if (id && isInWishlist(id)) {
            btn.classList.add('active');
            btn.innerHTML = '<i class="fa-solid fa-heart" style="color:var(--wine)"></i>';
        } else if (id) {
            btn.classList.remove('active');
            btn.innerHTML = '<i class="fa-regular fa-heart"></i>';
        }
    });
}

function renderWishlistPage() {
    const container = document.getElementById('wishlistGridContainer');
    if (!container) return;

    const list = getWishlist();
    if (list.length === 0) {
        container.innerHTML = `
            <div style="grid-column:1/-1;text-align:center;padding:70px 20px;background:var(--white);border-radius:var(--radius-md);border:1px dashed var(--border-gold)">
                <i class="fa-regular fa-heart" style="font-size:54px;color:var(--dusty-rose);margin-bottom:16px"></i>
                <h3 style="font-size:24px;margin-bottom:8px;color:var(--rich-black)">Your Wishlist is Empty</h3>
                <p style="color:var(--text-light);font-size:14.5px;margin-bottom:24px">Browse our latest collections and tap the heart icon to save your favorites.</p>
                <a href="products.html" class="btn btn-gold" style="padding:12px 28px">Explore Collection</a>
            </div>
        `;
        const countHeader = document.getElementById('wishlistCountText');
        if (countHeader) countHeader.textContent = '0 items saved';
        return;
    }

    const countHeader = document.getElementById('wishlistCountText');
    if (countHeader) countHeader.textContent = `${list.length} item${list.length > 1 ? 's' : ''} saved`;

    let html = '';
    list.forEach(item => {
        html += `
            <div class="product-card reveal visible">
                <div class="product-img-wrapper">
                    <img src="${item.image}" alt="${item.name}">
                    <button class="wishlist-icon-btn active" onclick="toggleWishlist(${item.id})" title="Remove from wishlist">
                        <i class="fa-solid fa-heart" style="color:var(--wine)"></i>
                    </button>
                </div>
                <div class="product-info-box">
                    <span class="product-category-name">${item.category || 'Apparel'}</span>
                    <h3><a href="product-details.html?id=${item.id}">${item.name}</a></h3>
                    <div class="product-price-row">
                        <span class="product-price">₹${item.price.toLocaleString('en-IN')}</span>
                        ${item.oldPrice ? `<span class="product-old-price">₹${item.oldPrice.toLocaleString('en-IN')}</span>` : ''}
                    </div>
                    <div class="product-actions">
                        <button class="btn-add-cart" onclick="addToCart(${item.id})">
                            <i class="fa-solid fa-bag-shopping"></i> Move to Bag
                        </button>
                    </div>
                </div>
            </div>
        `;
    });

    container.innerHTML = html;
}

function moveAllWishlistToCart() {
    const list = getWishlist();
    if (list.length === 0) {
        showToast('Wishlist is already empty', 'fa-circle-info');
        return;
    }
    list.forEach(item => addToCart(item.id));
    saveWishlist([]);
    showToast('All saved items moved to shopping bag! ✨', 'fa-bag-shopping');
    renderWishlistPage();
}

// =====================================================
// 5. SMART SIZE RECOMMENDATION CALCULATOR (BUST, WAIST, HIPS)
// =====================================================

function calculateSmartSize(bust, waist, hips, unit = 'cm') {
    let b = parseFloat(bust);
    let w = parseFloat(waist);
    let h = parseFloat(hips);

    if (isNaN(b) || isNaN(w) || isNaN(h) || b <= 0 || w <= 0 || h <= 0) {
        return { error: "Please enter valid measurements for bust, waist, and hips." };
    }

    // Convert inches to cm if necessary
    if (unit === 'in') {
        b *= 2.54;
        w *= 2.54;
        h *= 2.54;
    }

    let recommended = 'M';
    let fitAdvice = '';
    let confidence = '98%';

    if (b <= 84 && w <= 64 && h <= 90) {
        recommended = 'XS';
        fitAdvice = 'Tailored slim silhouette for petite frames (US 2-4 / UK 6-8).';
    } else if (b <= 88 && w <= 68 && h <= 94) {
        recommended = 'S';
        fitAdvice = 'Fitted contour with graceful ease around waist (US 4-6 / UK 8-10).';
    } else if (b <= 94 && w <= 74 && h <= 100) {
        recommended = 'M';
        fitAdvice = 'Classic balanced proportion fit (US 8-10 / UK 12-14).';
    } else if (b <= 102 && w <= 82 && h <= 108) {
        recommended = 'L';
        fitAdvice = 'Relaxed elegance with gentle draping along torso (US 12-14 / UK 16-18).';
    } else if (b <= 112 && w <= 92 && h <= 118) {
        recommended = 'XL';
        fitAdvice = 'Comfort-stretch tailored drape designed for curves (US 16-18 / UK 20-22).';
    } else {
        recommended = 'XXL';
        fitAdvice = 'Graceful plus-size silhouette with generous movement (US 20+).';
    }

    return {
        recommendedSize: recommended,
        fitAdvice: fitAdvice,
        confidence: confidence,
        measurements: { bust: b.toFixed(1), waist: w.toFixed(1), hips: h.toFixed(1), unit: 'cm' }
    };
}

// =====================================================
// 6. SMART STYLE ADVISOR ENGINE (OCCASION, STYLE, COLOR, BUDGET)
// =====================================================

function getSmartRecommendations(occasion, style, color, budgetMax) {
    const parsedBudget = Number(budgetMax);
    const maxBudget = (!isNaN(parsedBudget) && parsedBudget > 0) ? parsedBudget : 2500;

    const normOccasion = (occasion || 'Other').trim().toLowerCase();
    const normStyle = (style || 'Any Style').trim().toLowerCase();
    const normColor = (color || 'Any Color').trim().toLowerCase();

    const isAnyStyle = !normStyle || normStyle === 'any style' || normStyle === 'any';
    const isAnyColor = !normColor || normColor === 'any color' || normColor === 'any';
    const isOtherOccasion = !normOccasion || normOccasion === 'other';

    // Strict budget gate: NEVER return products above selected maximum budget
    const withinBudget = WM_CATALOG.filter(p => Number(p.price) <= maxBudget);

    if (withinBudget.length === 0) {
        return {
            exactMatches: [],
            similarSuggestions: [],
            budgetMax: maxBudget,
            totalWithinBudget: 0,
            criteria: { occasion: occasion || 'Other', style: style || 'Any Style', color: color || 'Any Color', budgetMax: maxBudget }
        };
    }

    // Actual WM_CATALOG categories: gown, kurti, anarkali, saree, jeans, party, accessories, casual
    const occasionCategoryMap = {
        'party': ['party', 'gown', 'accessories'],
        'date night': ['party', 'gown', 'accessories', 'casual'],
        'wedding': ['anarkali', 'saree', 'gown', 'accessories'],
        'festive': ['anarkali', 'saree', 'gown', 'kurti', 'accessories'],
        'office': ['kurti', 'jeans', 'casual'],
        'casual': ['jeans', 'kurti', 'casual', 'accessories'],
        'college': ['jeans', 'kurti', 'casual', 'accessories']
    };

    const styleAliasMap = {
        'party wear / glam': ['party wear / glam', 'bold & glam', 'glam & chic', 'party', 'glam'],
        'traditional & royal': ['traditional & royal', 'opulent & royal', 'traditional', 'royal', 'ethnic'],
        'casual chic': ['casual chic', 'effortless chic'],
        'classic & elegant': ['classic & elegant', 'timeless style', 'classic', 'elegant'],
        'modern minimalist': ['modern minimalist', 'minimalist'],
        'boho & relaxed': ['boho & relaxed', 'boho', 'relaxed'],
        'power & chic': ['power & chic', 'modern power chic', 'power'],
        'bold & glam': ['bold & glam', 'party wear / glam', 'glam & chic', 'bold', 'glam']
    };

    const colorAliasMap = {
        'black': ['black', 'noir', 'charcoal', 'onyx', 'ebony', 'jet'],
        'red': ['red', 'wine', 'burgundy', 'maroon', 'crimson', 'ruby', 'scarlet', 'berry'],
        'pink': ['pink', 'rose', 'blush', 'dusty rose', 'magenta', 'coral', 'fuchsia', 'peach', 'mauve'],
        'white': ['white', 'ivory', 'cream', 'pearl', 'off-white', 'alabaster'],
        'blue': ['blue', 'indigo', 'navy', 'denim', 'cobalt', 'azure', 'sapphire', 'sky'],
        'green': ['green', 'emerald', 'olive', 'sage', 'mint', 'forest', 'jade', 'teal'],
        'gold': ['gold', 'golden', 'gilded', 'champagne', 'metallic gold', 'brass', 'bronze'],
        'neutral': ['neutral', 'beige', 'camel', 'tan', 'caramel', 'ivory', 'cream', 'taupe', 'nude', 'brown', 'sand', 'khaki']
    };

    function matchesOccasion(product) {
        if (isOtherOccasion) return { matched: true, score: 10, reason: '' };
        const cat = (product.category || '').toLowerCase();
        const text = `${product.name || ''} ${product.style || ''} ${product.description || ''}`.toLowerCase();

        // Map legacy/friendly occasion labels cleanly
        let key = normOccasion;
        if (key.includes('party') || key.includes('gala')) key = 'party';
        else if (key.includes('date')) key = 'date night';
        else if (key.includes('wedding')) key = 'wedding';
        else if (key.includes('festive') || key.includes('traditional')) key = 'festive';
        else if (key.includes('office') || key.includes('work') || key.includes('executive')) key = 'office';
        else if (key.includes('college')) key = 'college';
        else if (key.includes('casual') || key.includes('weekend')) key = 'casual';

        const allowedCategories = occasionCategoryMap[key];
        if (!allowedCategories) return { matched: true, score: 10, reason: '' };

        // Special refinements for realistic fashion suitability
        if (key === 'office' && cat === 'casual' && text.includes('slip dress')) {
            return { matched: false, score: 0, reason: '' };
        }
        if (key === 'date night' && cat === 'casual' && !text.includes('dress') && !text.includes('dinner')) {
            return { matched: false, score: 0, reason: '' };
        }

        if (allowedCategories.includes(cat)) {
            const isPrimary = allowedCategories.indexOf(cat) < 2;
            return { matched: true, score: isPrimary ? 35 : 25, reason: occasion };
        }

        // Secondary keyword suitability for glamorous/formal occasions
        if (key === 'party' && (text.includes('party') || text.includes('glam') || text.includes('gala') || text.includes('cocktail'))) {
            return { matched: true, score: 25, reason: occasion };
        }
        if (key === 'office' && (text.includes('blazer') || text.includes('boardroom') || text.includes('tailored'))) {
            return { matched: true, score: 30, reason: occasion };
        }

        return { matched: false, score: 0, reason: '' };
    }

    function matchesStyle(product) {
        if (isAnyStyle) return { matched: true, exact: false, score: 10, reason: '' };
        const prodStyle = (product.style || '').toLowerCase();
        if (!prodStyle) return { matched: false, exact: false, score: 0, reason: '' };

        if (prodStyle === normStyle) {
            return { matched: true, exact: true, score: 35, reason: product.style };
        }

        const aliases = styleAliasMap[normStyle] || [normStyle];
        if (aliases.some(alias => prodStyle.includes(alias) || alias.includes(prodStyle))) {
            return { matched: true, exact: false, score: 28, reason: product.style };
        }

        return { matched: false, exact: false, score: 0, reason: '' };
    }

    function matchesColor(product) {
        if (isAnyColor) return { matched: true, exact: false, score: 10, reason: '' };
        const prodColor = (product.color || product.colour || '').toLowerCase();
        const prodName = (product.name || '').toLowerCase();

        const aliases = colorAliasMap[normColor] || [normColor];

        // Primary match on product's color field
        if (aliases.some(alias => prodColor.includes(alias))) {
            return { matched: true, exact: true, score: 30, reason: product.color || product.colour };
        }

        // Secondary word-boundary match on product name (e.g., "Red Anarkali Suit", "Black Evening Gown", "Pink Kurti")
        const nameMatch = aliases.some(alias => {
            const escaped = alias.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
            return new RegExp(`\\b${escaped}\\b`, 'i').test(prodName);
        });
        if (nameMatch) {
            return { matched: true, exact: false, score: 24, reason: color };
        }

        return { matched: false, exact: false, score: 0, reason: '' };
    }

    const exactCandidates = [];
    const similarCandidates = [];

    withinBudget.forEach(product => {
        const occ = matchesOccasion(product);
        const sty = matchesStyle(product);
        const col = matchesColor(product);

        const matchReasons = [];
        if (!isOtherOccasion && occ.matched && occ.reason) matchReasons.push(occ.reason);
        if (!isAnyStyle && sty.matched && sty.reason) matchReasons.push(sty.reason);
        if (!isAnyColor && col.matched && col.reason) matchReasons.push(col.reason);

        const activeFilterCount =
            (isOtherOccasion ? 0 : 1) +
            (isAnyStyle ? 0 : 1) +
            (isAnyColor ? 0 : 1);

        const matchedFilterCount =
            (!isOtherOccasion && occ.matched ? 1 : 0) +
            (!isAnyStyle && sty.matched ? 1 : 0) +
            (!isAnyColor && col.matched ? 1 : 0);

        const totalScore = occ.score + sty.score + col.score + (Number(product.rating || 4.5) * 2);

        const enriched = {
            ...product,
            _matchScore: totalScore,
            _matchedCount: matchedFilterCount,
            _matchReasons: matchReasons
        };

        if (occ.matched && sty.matched && col.matched) {
            exactCandidates.push(enriched);
        } else if (activeFilterCount > 0 && matchedFilterCount > 0) {
            // Only suggest products within budget that match at least one active preference (never random products)
            similarCandidates.push(enriched);
        }
    });

    const sortByRelevance = (a, b) => {
        if (b._matchedCount !== a._matchedCount) return b._matchedCount - a._matchedCount;
        if (b._matchScore !== a._matchScore) return b._matchScore - a._matchScore;
        return Number(b.rating || 0) - Number(a.rating || 0);
    };

    exactCandidates.sort(sortByRelevance);
    similarCandidates.sort(sortByRelevance);

    const exactMatches = exactCandidates.slice(0, 4);
    const similarSuggestions = exactMatches.length === 0 ? similarCandidates.slice(0, 4) : [];

    return {
        exactMatches,
        similarSuggestions,
        budgetMax: maxBudget,
        totalWithinBudget: withinBudget.length,
        criteria: {
            occasion: occasion || 'Other',
            style: style || 'Any Style',
            color: color || 'Any Color',
            budgetMax: maxBudget
        }
    };
}

// =====================================================
// 7. HYPERLOCAL 20-MINUTE EXPRESS DELIVERY LOGIC
// =====================================================

function check20MinEligibility(customerAddress, selectedStoreId = 1) {
    const store = WM_STORES.find(s => s.id === Number(selectedStoreId)) || WM_STORES[0];
    const availablePartner = WM_PARTNERS.find(p => p.available);

    // Rule 1: Distance under 5 km
    const isNearby = store.distanceKm <= 5.0;

    // Rule 2: Store is currently open
    const isStoreOpen = store.status.toLowerCase().includes('open');

    // Rule 3: Available delivery partner
    const hasPartner = !!availablePartner;

    // Calculate Estimated Minutes
    // Prep time + travel time (estimated at 2.5 min per km)
    const travelTimeMins = Math.round(store.distanceKm * 2.5);
    const estimatedMinutes = store.prepTimeMins + travelTimeMins + 2; // 2 min buffer

    const isEligible = isNearby && isStoreOpen && hasPartner && estimatedMinutes <= 25;

    return {
        eligible: isEligible,
        deliveryType: isEligible ? "Express 20-Minute Delivery" : "Standard Local Delivery",
        estimatedMinutes: isEligible ? estimatedMinutes : 60,
        fulfillingStore: store,
        deliveryPartner: availablePartner || WM_PARTNERS[0],
        distanceKm: store.distanceKm,
        reason: isEligible
            ? `Eligible for Hyperlocal Express! Fulfilling from ${store.name} (${store.distanceKm} km away).`
            : `Standard delivery selected. Distance or store operating hours revised.`
    };
}

// =====================================================
// 8. ORDER PLACEMENT & DYNAMIC ORDER TRACKING ENGINE
// =====================================================

function getOrders() {
    try {
        return JSON.parse(localStorage.getItem('wmOrders') || '[]');
    } catch (e) {
        return [];
    }
}

function saveOrders(orders) {
    localStorage.setItem('wmOrders', JSON.stringify(orders));
}

function getOrderById(orderId) {
    const orders = getOrders();
    return orders.find(o => o.orderId.toLowerCase() === orderId.toLowerCase()) || null;
}

function placeHyperlocalOrder(customerInfo = {}) {
    const cart = getCart();
    if (cart.length === 0) {
        showToast('Your shopping bag is empty!', 'fa-circle-exclamation');
        return null;
    }

    let storedUser = null;
    try { storedUser = JSON.parse(localStorage.getItem('wmUser')); } catch (e) { }

    const storeId = document.getElementById('selectedStoreInput')?.value || cart[0]?.storeId || 1;
    const eligibility = check20MinEligibility(customerInfo.address || 'Mumbai', storeId);

    const totals = getOrderTotals();
    const subtotal = totals.subtotal;
    const discountAmount = totals.discount;
    const total = totals.total;

    const orderNumber = 'WM-' + new Date().getFullYear() + '-' + Math.floor(1000 + Math.random() * 9000);

    const newOrder = {
        orderId: customerInfo.orderId || orderNumber,
        userId: customerInfo.userId || (storedUser && storedUser.id ? storedUser.id : 1),
        createdAt: new Date().toISOString(),
        items: [...cart],
        subtotal: subtotal,
        discount: discountAmount,
        totalAmount: total,
        deliveryType: eligibility.eligible ? "Express (Target ≈20 Mins)" : "Standard Delivery",
        estimatedMinutes: eligibility.estimatedMinutes,
        status: customerInfo.status || "Order Confirmed",
        statusCode: customerInfo.statusCode || 1,
        paymentStatus: customerInfo.paymentStatus || "PENDING",
        store: eligibility.fulfillingStore,
        partner: eligibility.deliveryPartner,
        customer: {
            name: customerInfo.name || (storedUser && storedUser.name ? storedUser.name : "Sophia Williams"),
            email: customerInfo.email || (storedUser && storedUser.email ? storedUser.email : "sophia@wardrobemuse.com"),
            phone: customerInfo.phone || (storedUser && storedUser.phone ? storedUser.phone : "+91 98200 55667"),
            address: customerInfo.address || "12 Fashion Street, Mumbai",
            paymentMethod: customerInfo.paymentMethod || "COD"
        }
    };

    const orders = getOrders();
    orders.unshift(newOrder);
    saveOrders(orders);

    if (typeof WM_API !== 'undefined' && WM_API.syncCreateOrder) {
        WM_API.syncCreateOrder(newOrder);
    }

    // Clear cart
    localStorage.removeItem('wmCart');
    localStorage.removeItem('wmPromo');
    updateCartBadge();

    return newOrder;
}

// Order Tracking Live Renderer & Simulator
function renderTrackingPage() {
    const urlParams = new URLSearchParams(window.location.search);
    const orderIdParam = urlParams.get('orderId') || urlParams.get('id');

    let order = null;
    if (orderIdParam) {
        order = getOrderById(orderIdParam);
    }

    if (!order) {
        const orders = getOrders();
        order = orders[0] || null;
    }

    const detailsBox = document.getElementById('orderTrackingResult');
    if (!detailsBox) return;

    if (!order) {
        detailsBox.innerHTML = `
            <div style="text-align:center;padding:40px;background:var(--white);border-radius:var(--radius-md);border:1px dashed var(--border-gold)">
                <i class="fa-solid fa-truck-fast" style="font-size:42px;color:var(--gold);margin-bottom:12px"></i>
                <h3 style="font-size:22px;margin-bottom:6px">No Orders Found</h3>
                <p style="color:var(--text-light);font-size:14px">Please enter a valid order number or place an order first.</p>
            </div>
        `;
        return;
    }

    detailsBox.style.display = 'block';

    // Simulate real-time progress for demo
    const elapsedMinutes = Math.floor((new Date() - new Date(order.createdAt)) / 60000);
    let currentStep = 1;
    let statusText = "Order Confirmed & Sent to Store";

    if (elapsedMinutes >= 8) {
        currentStep = 4;
        statusText = "Delivered to Doorstep";
    } else if (elapsedMinutes >= 4) {
        currentStep = 3;
        statusText = "Out for Delivery with Partner";
    } else if (elapsedMinutes >= 2) {
        currentStep = 2;
        statusText = "Preparing at Local Boutique";
    }

    const itemsSummary = order.items.map(i => `${i.name} (${i.size}) × ${i.qty}`).join(', ');

    detailsBox.innerHTML = `
        <div style="background:var(--white);border-radius:var(--radius-md);padding:28px;box-shadow:var(--shadow-sm);border:1.5px solid var(--border-gold);margin-bottom:30px">
            <div style="display:flex;justify-content:space-between;align-items:flex-start;flex-wrap:wrap;gap:12px;margin-bottom:20px;padding-bottom:16px;border-bottom:1px solid var(--border-subtle)">
                <div>
                    <span class="badge badge-express" style="margin-bottom:6px">⚡ ${order.deliveryType}</span>
                    <h2 style="font-size:26px;color:var(--rich-black)">Order #${order.orderId}</h2>
                    <p style="color:var(--text-light);font-size:13px">Placed on ${new Date(order.createdAt).toLocaleDateString()} at ${new Date(order.createdAt).toLocaleTimeString()}</p>
                </div>
                <div style="text-align:right">
                    <span style="font-size:12px;color:var(--text-light);display:block">Estimated Arrival:</span>
                    <strong style="font-size:20px;color:var(--wine)">~ ${order.estimatedMinutes} Minutes</strong>
                </div>
            </div>

            <!-- Hyperlocal Boutique & Partner Cards -->
            <div style="display:grid;grid-template-columns:1fr 1fr;gap:16px;margin-bottom:24px">
                <div style="background:var(--soft-ivory);padding:14px 18px;border-radius:var(--radius-sm)">
                    <div style="font-size:12px;color:var(--wine);font-weight:600;text-transform:uppercase;margin-bottom:4px"><i class="fa-solid fa-store"></i> Fulfilling Boutique</div>
                    <strong style="font-size:14.5px;color:var(--rich-black);display:block">${order.store?.name || 'Velvet Silk Boutique'}</strong>
                    <span style="font-size:12px;color:var(--text-mid)">${order.store?.address || '12 Fashion Blvd, Downtown'}</span>
                </div>
                <div style="background:var(--soft-ivory);padding:14px 18px;border-radius:var(--radius-sm)">
                    <div style="font-size:12px;color:var(--express-green);font-weight:600;text-transform:uppercase;margin-bottom:4px"><i class="fa-solid fa-motorcycle"></i> Delivery Executive</div>
                    <strong style="font-size:14.5px;color:var(--rich-black);display:block">${order.partner?.name || 'Alex Reynolds'} (${order.partner?.vehicle || 'EV Scooter'})</strong>
                    <span style="font-size:12px;color:var(--text-mid);display:flex;align-items:center;gap:6px">
                        <i class="fa-solid fa-phone" style="font-size:10px"></i> ${order.partner?.phone || '+91 98765 43210'} &nbsp;⭐ ${order.partner?.rating || '4.9'}
                    </span>
                </div>
            </div>

            <!-- Progression Timeline -->
            <div class="timeline" style="margin:20px 0">
                <div class="timeline-item">
                    <div class="timeline-icon ${currentStep >= 1 ? 'completed' : ''}"><i class="fa-solid fa-check"></i></div>
                    <h4 style="font-size:16px;margin-bottom:2px">1. Order Placed & Confirmed</h4>
                    <p style="color:var(--text-light);font-size:12.5px">Order transmitted to boutique inventory management system.</p>
                </div>
                <div class="timeline-item">
                    <div class="timeline-icon ${currentStep >= 2 ? 'completed' : (currentStep === 1 ? 'active' : '')}">
                        <i class="fa-solid fa-box-open"></i>
                    </div>
                    <h4 style="font-size:16px;margin-bottom:2px">2. Boutique Packaging</h4>
                    <p style="color:var(--text-light);font-size:12.5px">Items inspected and packaged in secure Wardrobe Muse boutique packaging.</p>
                </div>
                <div class="timeline-item">
                    <div class="timeline-icon ${currentStep >= 3 ? 'completed' : (currentStep === 2 ? 'active' : '')}">
                        <i class="fa-solid fa-truck-fast"></i>
                    </div>
                    <h4 style="font-size:16px;margin-bottom:2px">3. Out for Express Delivery</h4>
                    <p style="color:var(--text-light);font-size:12.5px">${order.partner?.name || 'Alex Reynolds'} is on the way via ${order.partner?.vehicle || 'EV Scooter'}.</p>
                </div>
                <div class="timeline-item">
                    <div class="timeline-icon ${currentStep >= 4 ? 'completed' : ''}"><i class="fa-solid fa-house-chimney-check"></i></div>
                    <h4 style="font-size:16px;margin-bottom:2px">4. Delivered to Doorstep</h4>
                    <p style="color:var(--text-light);font-size:12.5px">Delivered with contactless signature.</p>
                </div>
            </div>

            <!-- Order Items Detail -->
            <div style="background:var(--soft-ivory);padding:16px 20px;border-radius:var(--radius-sm);margin-top:20px;font-size:13.5px">
                <div style="display:flex;justify-content:space-between;margin-bottom:4px">
                    <span style="color:var(--text-mid)">Ordered Items:</span>
                    <strong>${itemsSummary}</strong>
                </div>
                <div style="display:flex;justify-content:space-between">
                    <span style="color:var(--text-mid)">Total Amount:</span>
                    <strong style="color:var(--wine);font-size:16px">₹${order.totalAmount.toLocaleString('en-IN')}</strong>
                </div>
            </div>
        </div>
    `;
}

// =====================================================
// 9. MULTI-ROLE DEMO SWITCHER (CUSTOMER, STORE, PARTNER, ADMIN)
// =====================================================

function getActiveRole() {
    try {
        const u = JSON.parse(localStorage.getItem('wmUser') || '{}');
        return u.role || 'customer';
    } catch (e) {
        return 'customer';
    }
}

function setActiveRole(role) {
    console.warn("Client-side role switching is disabled. User roles are authenticated via the database.");
}

// =====================================================
// 10. PRODUCT DETAIL PAGE RENDERER
// =====================================================

function renderProductDetailPage() {
    const urlParams = new URLSearchParams(window.location.search);
    const productId = urlParams.get('id') || 1;
    const product = WM_CATALOG.find(p => p.id === Number(productId)) || WM_CATALOG[0];

    // Page title
    document.title = `${product.name} | Wardrobe Muse`;

    // Elements
    const titleEl = document.getElementById('detailTitle');
    const brandEl = document.getElementById('detailBrand');
    const priceEl = document.getElementById('detailPrice');
    const oldPriceEl = document.getElementById('detailOldPrice');
    const discountEl = document.getElementById('detailDiscount');
    const descEl = document.getElementById('detailDescription');
    const mainImgEl = document.getElementById('detailMainImage');
    const thumbsContainer = document.getElementById('detailThumbsContainer');
    const sizesContainer = document.getElementById('detailSizesContainer');
    const storeAvailBox = document.getElementById('detailStoreAvailBox');

    if (titleEl) titleEl.textContent = product.name;
    if (brandEl) brandEl.textContent = product.brand;
    if (priceEl) priceEl.textContent = `₹${product.price.toLocaleString('en-IN')}`;
    if (oldPriceEl) oldPriceEl.textContent = product.oldPrice ? `₹${product.oldPrice.toLocaleString('en-IN')}` : '';
    if (discountEl) discountEl.textContent = product.discount || '';
    if (descEl) descEl.textContent = product.description;

    if (mainImgEl && product.images && product.images.length > 0) {
        mainImgEl.src = product.images[0];
        mainImgEl.alt = product.name;
    }

    const tryOnLink = document.getElementById('detailTryOnLink');
    if (tryOnLink) {
        tryOnLink.href = `fitting-room.html?productId=${product.id}`;
    }

    // Thumbs
    if (thumbsContainer && product.images) {
        let thumbsHtml = '';
        product.images.forEach((img, idx) => {
            thumbsHtml += `
                <div class="product-thumb ${idx === 0 ? 'active' : ''}" onclick="switchDetailImage('${img}', this)">
                    <img src="${img}" alt="${product.name} view ${idx + 1}">
                </div>
            `;
        });
        thumbsContainer.innerHTML = thumbsHtml;
    }

    // Sizes
    if (sizesContainer && product.sizes) {
        let sizesHtml = '';
        product.sizes.forEach((s, idx) => {
            sizesHtml += `
                <button class="size-pill ${idx === 0 ? 'active' : ''}" onclick="selectDetailSize('${s}', this)">${s}</button>
            `;
        });
        sizesContainer.innerHTML = sizesHtml;
    }

    // Local Store Stock Box
    if (storeAvailBox) {
        let storeRows = '';
        WM_STORES.forEach(st => {
            const stockCount = (product.stock && product.stock[st.id]) !== undefined ? product.stock[st.id] : 3;
            const inStock = stockCount > 0;
            storeRows += `
                <div style="display:flex;justify-content:space-between;align-items:center;padding:8px 0;border-bottom:1px solid var(--border-subtle);font-size:13px">
                    <div>
                        <strong style="color:var(--rich-black)">${st.name}</strong>
                        <span style="display:block;color:var(--text-light);font-size:11.5px">${st.distanceKm} km away &nbsp;·&nbsp; ${st.status}</span>
                    </div>
                    <span style="font-weight:600;color:${inStock ? 'var(--express-green)' : 'var(--text-muted)'}">
                        ${inStock ? `✓ ${stockCount} in stock (Express ~20m)` : 'Out of stock'}
                    </span>
                </div>
            `;
        });

        storeAvailBox.innerHTML = `
            <div class="boutique-stock-header">
                <strong><i class="fa-solid fa-store" style="color:var(--wine)"></i> Nearby Boutique Availability</strong>
                <span class="badge badge-express">⚡ Fast Local Pickup/Delivery</span>
            </div>
            ${storeRows}
        `;
    }
}

function switchDetailImage(src, thumbEl) {
    const mainImg = document.getElementById('detailMainImage');
    if (mainImg) mainImg.src = src;
    document.querySelectorAll('.product-thumb').forEach(t => t.classList.remove('active'));
    if (thumbEl) thumbEl.classList.add('active');
}

function selectDetailSize(size, pillEl) {
    document.querySelectorAll('.size-pill').forEach(p => p.classList.remove('active'));
    if (pillEl) pillEl.classList.add('active');
    document.getElementById('selectedSizeInput')?.setAttribute('value', size);
}

function addCurrentProductToCart(redirectToCheckout = false) {
    const urlParams = new URLSearchParams(window.location.search);
    const productId = urlParams.get('id') || 1;
    const activeSizeBtn = document.querySelector('.size-pill.active');
    const size = activeSizeBtn ? activeSizeBtn.textContent.trim() : 'M';
    addToCart(productId, size);
    if (redirectToCheckout) {
        window.location.href = 'checkout.html';
    }
}

function buyNowCurrentProduct() {
    addCurrentProductToCart(true);
}

function renderCheckoutPage() {
    const container = document.getElementById('checkoutOrderItemsContainer');
    if (!container) return;

    const cart = getCart();
    const placeOrderBtn = document.getElementById('placeOrderBtn');

    if (cart.length === 0) {
        container.innerHTML = `<p style="color:var(--text-light);font-size:13.5px;padding:12px 0">Your shopping bag is empty. <a href="products.html" style="color:var(--wine);font-weight:600;text-decoration:underline">Continue shopping</a></p>`;
        if (document.getElementById('checkoutSubtotal')) document.getElementById('checkoutSubtotal').textContent = '₹0';
        if (document.getElementById('checkoutProductOfferRow')) document.getElementById('checkoutProductOfferRow').style.display = 'none';
        if (document.getElementById('checkoutDelivery')) document.getElementById('checkoutDelivery').textContent = '₹0';
        if (document.getElementById('checkoutDiscount')) document.getElementById('checkoutDiscount').textContent = '- ₹0';
        if (document.getElementById('checkoutTotal')) document.getElementById('checkoutTotal').textContent = '₹0';
        const promoMsg = document.getElementById('promoMessage');
        if (promoMsg) promoMsg.textContent = '';
        const promoInput = document.getElementById('promoCodeInput');
        if (promoInput) {
            promoInput.value = '';
            promoInput.readOnly = false;
        }
        toggleCouponButtons(false);
        if (placeOrderBtn) {
            placeOrderBtn.disabled = true;
            placeOrderBtn.style.opacity = '0.5';
            placeOrderBtn.style.cursor = 'not-allowed';
        }
        if (typeof updateCheckoutActionLabel === 'function') updateCheckoutActionLabel();
        return;
    }

    if (placeOrderBtn) {
        placeOrderBtn.disabled = false;
        placeOrderBtn.style.opacity = '1';
        placeOrderBtn.style.cursor = 'pointer';
    }

    let html = '';
    cart.forEach(item => {
        const qty = Number(item.qty || 1);
        const unitPrice = Number(item.price || 0);
        const itemTotal = unitPrice * qty;
        const catalogMatch = WM_CATALOG.find(p => p.id === Number(item.id));
        const oldPrice = Number(item.oldPrice || (catalogMatch ? catalogMatch.oldPrice : 0) || 0);
        const offerBadge = oldPrice > unitPrice
            ? `<span style="font-size:11px;color:var(--express-green);font-weight:600;display:block">Offer saved ₹${((oldPrice - unitPrice) * qty).toLocaleString('en-IN')}</span>`
            : '';
        html += `
            <div style="display:flex;gap:12px;align-items:center;margin-bottom:14px;padding-bottom:12px;border-bottom:1px solid var(--border-subtle)">
                <img src="${item.image}" alt="${item.name}" style="width:52px;height:68px;object-fit:cover;border-radius:var(--radius-sm)">
                <div style="flex:1">
                    <strong style="font-size:13.5px;color:var(--rich-black);display:block">${item.name}</strong>
                    <span style="font-size:12px;color:var(--text-light)">Size: ${item.size} · Qty: ${qty} · ₹${unitPrice.toLocaleString('en-IN')} each</span>
                    <span style="font-size:11.5px;color:var(--wine);display:block"><i class="fa-solid fa-store"></i> ${item.storeName || 'Downtown Boutique'}</span>
                    ${offerBadge}
                </div>
                <div style="text-align:right">
                    <span style="font-weight:700;font-size:14px;color:var(--wine);display:block">₹${itemTotal.toLocaleString('en-IN')}</span>
                    ${oldPrice > unitPrice ? `<span style="font-size:11.5px;color:var(--text-muted);text-decoration:line-through">₹${(oldPrice * qty).toLocaleString('en-IN')}</span>` : ''}
                </div>
            </div>
        `;
    });
    container.innerHTML = html;

    const totals = getOrderTotals();

    if (document.getElementById('checkoutSubtotal')) {
        document.getElementById('checkoutSubtotal').textContent = `₹${totals.subtotal.toLocaleString('en-IN')}`;
    }
    const offerRow = document.getElementById('checkoutProductOfferRow');
    const offerVal = document.getElementById('checkoutProductOffer');
    if (offerRow && offerVal) {
        if (totals.productSavings > 0) {
            offerRow.style.display = 'flex';
            offerVal.textContent = `Saved ₹${totals.productSavings.toLocaleString('en-IN')}`;
        } else {
            offerRow.style.display = 'none';
        }
    }
    const delEl = document.getElementById('checkoutDelivery');
    if (delEl) {
        if (totals.deliveryCharges === 0) {
            delEl.textContent = 'FREE (~20 Mins)';
            delEl.style.color = 'var(--express-green)';
        } else {
            delEl.textContent = `₹${totals.deliveryCharges}`;
            delEl.style.color = 'var(--rich-black)';
        }
    }
    if (document.getElementById('checkoutDiscount')) {
        document.getElementById('checkoutDiscount').textContent = `- ₹${totals.discount.toLocaleString('en-IN')}`;
    }
    if (document.getElementById('checkoutTotal')) {
        document.getElementById('checkoutTotal').textContent = `₹${totals.total.toLocaleString('en-IN')}`;
    }

    const promoMsg = document.getElementById('promoMessage');
    if (promoMsg) {
        if (totals.isApplied) {
            promoMsg.textContent = '✓ Code MUSE10 Applied: 10% Discount';
            promoMsg.style.color = 'var(--express-green)';
        } else {
            promoMsg.textContent = '';
        }
    }
    toggleCouponButtons(totals.isApplied);
    if (typeof updateCheckoutActionLabel === 'function') updateCheckoutActionLabel();
}

// Helper to get store name from storeId
function getStoreName(storeId) {
    const s = WM_STORES.find(st => st.id === Number(storeId));
    return s ? s.name : "Velvet Silk Boutique — Downtown";
}

// =====================================================
// 11. GLOBAL EVENT LISTENERS & DOM LOAD
// =====================================================

document.addEventListener('DOMContentLoaded', () => {
    updateCartBadge();
    updateWishlistBadge();
    syncWishlistButtons();
    initReveal();

    if (document.getElementById('cartItemsContainer')) renderCartPage();
    if (document.getElementById('wishlistGridContainer')) renderWishlistPage();
    if (document.getElementById('orderTrackingResult')) renderTrackingPage();
    if (document.getElementById('detailTitle')) renderProductDetailPage();
    if (document.getElementById('checkoutOrderItemsContainer')) renderCheckoutPage();

    const promoInput = document.getElementById('promoCodeInput');
    if (promoInput) {
        promoInput.addEventListener('keydown', (e) => {
            if (e.key === 'Enter' && !promoInput.readOnly) {
                e.preventDefault();
                applyPromoCode();
            }
        });
    }

    // Fetch and sync live data from MySQL backend if available
    if (typeof WM_API !== 'undefined' && WM_API.syncProducts) {
        WM_API.syncProducts();
    }
});

// =====================================================
// 12. MYSQL BACKEND API INTEGRATION (SPRING BOOT REST)
// =====================================================
const WM_API_BASE = (window.location.protocol === 'http:' || window.location.protocol === 'https:') && window.location.port === '8080'
    ? '/api'
    : 'http://localhost:8080/api';

const WM_API = {
    async checkStatus() {
        try {
            const res = await fetch(`${WM_API_BASE}/status`);
            return await res.json();
        } catch (e) {
            return null;
        }
    },

    async fetchStores() {
        try {
            const res = await fetch(`${WM_API_BASE}/stores`);
            if (res.ok) {
                const data = await res.json();
                if (Array.isArray(data) && data.length > 0) {
                    WM_STORES.length = 0;
                    data.forEach(s => WM_STORES.push({
                        id: s.id || s.storeId,
                        name: s.name || s.storeName,
                        address: s.address,
                        city: s.city,
                        pincode: s.pincode,
                        phone: s.phone,
                        distanceKm: s.distanceKm,
                        status: s.status,
                        prepTimeMins: s.prepTimeMins,
                        expressAvailable: s.expressAvailable
                    }));
                }
            }
        } catch (e) { }
    },

    async fetchProducts() {
        try {
            const res = await fetch(`${WM_API_BASE}/products`);
            if (!res.ok) throw new Error('API unreachable');
            const data = await res.json();
            if (Array.isArray(data) && data.length > 0) {
                return data.map(p => {
                    let images = [p.image || 'images/gown.jpg'];
                    if (p.imagesJson) {
                        try { images = JSON.parse(p.imagesJson); } catch (e) { }
                    }
                    let sizes = ["XS", "S", "M", "L", "XL"];
                    if (p.sizes) {
                        sizes = p.sizes.split(',').map(s => s.trim());
                    }
                    return {
                        id: p.id,
                        name: p.name,
                        brand: p.brand,
                        category: p.category,
                        style: p.style,
                        color: p.color || p.colour || '',
                        price: Number(p.price),
                        oldPrice: p.oldPrice ? Number(p.oldPrice) : null,
                        discount: p.discount,
                        rating: p.rating,
                        reviewsCount: p.reviewsCount,
                        description: p.description,
                        images: images,
                        sizes: sizes,
                        isExpress: p.isExpress !== false,
                        collection: p.collection || 'best',
                        badge: p.badge || (p.isExpress ? '⚡ 20-MIN' : 'NEW')
                    };
                });
            }
        } catch (e) {
            // Backend offline - gracefully continue with built-in catalog
        }
        return null;
    },

    async syncProducts() {
        await this.fetchStores();
        const dbProducts = await this.fetchProducts();
        if (dbProducts && dbProducts.length > 0) {
            WM_CATALOG.length = 0;
            dbProducts.forEach(p => WM_CATALOG.push(p));
            if (typeof renderProductsCatalog === 'function') {
                renderProductsCatalog();
            }
            if (document.getElementById('detailTitle')) {
                renderProductDetailPage();
            }
        }
    },

    getActiveUserId() {
        try {
            const u = JSON.parse(localStorage.getItem('wmUser'));
            if (u && u.id) return u.id;
        } catch (e) { }
        return 1;
    },

    async syncCartAdd(item) {
        try {
            await fetch(`${WM_API_BASE}/cart/add`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    userId: this.getActiveUserId(),
                    productId: item.id,
                    size: item.size,
                    color: item.color,
                    storeId: item.storeId,
                    qty: item.qty || 1
                })
            });
        } catch (e) { }
    },

    async syncWishlistToggle(productId) {
        try {
            await fetch(`${WM_API_BASE}/wishlist/toggle?userId=${this.getActiveUserId()}&productId=${productId}`, {
                method: 'POST'
            });
        } catch (e) { }
    },

    async syncCreateOrder(order) {
        try {
            let storedUser = null;
            try { storedUser = JSON.parse(localStorage.getItem('wmUser')); } catch (e) { }

            const payload = {
                orderId: order.orderId,
                userId: order.userId || this.getActiveUserId(),
                customerName: order.customer?.name || (storedUser ? storedUser.name : "Sophia Williams"),
                customerEmail: order.customer?.email || (storedUser ? storedUser.email : "sophia@wardrobemuse.com"),
                customerPhone: order.customer?.phone || (storedUser ? storedUser.phone : "+91 98200 55667"),
                deliveryAddress: order.customer?.address || "12 Fashion Street, Mumbai",
                paymentMethod: order.customer?.paymentMethod || "COD",
                paymentStatus: order.paymentStatus || "PENDING",
                promoCode: order.promoCode || (localStorage.getItem('wmPromo') || ''),
                subtotal: order.subtotal,
                discount: order.discount,
                totalAmount: order.totalAmount,
                deliveryType: order.deliveryType,
                estimatedMinutes: order.estimatedMinutes,
                status: order.status,
                statusCode: order.statusCode || 1,
                storeId: order.store?.id || 1,
                partnerId: order.partner?.id || 101,
                items: (order.items || []).map(i => ({
                    productId: i.id,
                    name: i.name,
                    image: i.image,
                    size: i.size,
                    color: i.color,
                    price: i.price,
                    qty: i.qty,
                    itemTotal: i.price * i.qty
                }))
            };

            await fetch(`${WM_API_BASE}/orders`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
        } catch (e) { }
    }
};

function initProductSliders() {
    document.querySelectorAll('.product-img-slider').forEach(slider => {
        const track = slider.querySelector('.slider-track');
        const images = track ? track.querySelectorAll('img') : [];
        const dots = slider.querySelectorAll('.slider-dots .dot');
        const prevBtn = slider.querySelector('.prev-arrow');
        const nextBtn = slider.querySelector('.next-arrow');
        let currentIndex = 0;

        function updateSlider(idx) {
            if (images.length === 0) return;
            currentIndex = (idx + images.length) % images.length;
            if (track) track.style.transform = `translateX(-${currentIndex * 100}%)`;
            dots.forEach((d, i) => d.classList.toggle('active', i === currentIndex));
        }

        prevBtn?.addEventListener('click', (e) => { e.preventDefault(); e.stopPropagation(); updateSlider(currentIndex - 1); });
        nextBtn?.addEventListener('click', (e) => { e.preventDefault(); e.stopPropagation(); updateSlider(currentIndex + 1); });
        dots.forEach((dot, i) => {
            dot.addEventListener('click', (e) => { e.preventDefault(); e.stopPropagation(); updateSlider(i); });
        });
    });
}

// Global User Logout: Clears all session and local storage tokens and returns to Login
function handleUserLogout() {
    try {
        sessionStorage.clear();
        localStorage.removeItem('wmUser');
        localStorage.removeItem('wmAdminUser');
        localStorage.removeItem('wmManagerUser');
        localStorage.removeItem('wmDeliveryUser');
    } catch (e) { }
    window.location.replace('login.html');
}
