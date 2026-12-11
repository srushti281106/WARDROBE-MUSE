/* ============================================================================
 * Wardrobe Muse — Shared Auth Input Validation (auth-validation.js)
 * Single source of truth for Login & Registration mobile/password validation.
 * ============================================================================ */

(function (global) {
    'use strict';

    const MOBILE_REGEX = /^[0-9]{10}$/;
    const SPECIAL_CHAR_REGEX = /[^A-Za-z0-9\s]/;

    /**
     * Validate a 10-digit numeric-only mobile number (0-9).
     */
    function validateMobile(rawValue) {
        const value = rawValue == null ? '' : String(rawValue);
        if (!value) {
            return {
                valid: false,
                cleaned: '',
                message: 'Mobile number is required (10 digits, 0–9 only).'
            };
        }
        if (/[^0-9]/.test(value)) {
            return {
                valid: false,
                cleaned: value.replace(/\D/g, '').slice(0, 10),
                message: 'Mobile number must contain digits only (0–9). No letters, spaces, or symbols allowed.'
            };
        }
        if (value.length < 10) {
            return {
                valid: false,
                cleaned: value,
                message: `Mobile number is incomplete (${value.length}/10 digits). Enter exactly 10 digits.`
            };
        }
        if (value.length > 10 || !MOBILE_REGEX.test(value)) {
            return {
                valid: false,
                cleaned: value.slice(0, 10),
                message: 'Mobile number must be exactly 10 digits (0–9 only).'
            };
        }
        return {
            valid: true,
            cleaned: value,
            message: ''
        };
    }

    /**
     * Validate password strength rules:
     *  - Minimum 8 characters
     *  - At least 1 uppercase letter (A-Z)
     *  - At least 1 lowercase letter (a-z)
     *  - At least 1 digit (0-9)
     *  - At least 1 special character (e.g. @, #, $, %, !, *)
     */
    function validatePassword(password) {
        const value = password == null ? '' : String(password);
        const checks = {
            length: value.length >= 8,
            uppercase: /[A-Z]/.test(value),
            lowercase: /[a-z]/.test(value),
            digit: /[0-9]/.test(value),
            special: SPECIAL_CHAR_REGEX.test(value)
        };

        const missing = [];
        if (!checks.length) missing.push('at least 8 characters');
        if (!checks.uppercase) missing.push('one uppercase letter (A–Z)');
        if (!checks.lowercase) missing.push('one lowercase letter (a–z)');
        if (!checks.digit) missing.push('one digit (0–9)');
        if (!checks.special) missing.push('one special character (e.g. @, #, $, %, !, *)');

        const valid = missing.length === 0;
        const message = valid
            ? ''
            : 'Password is missing: ' + missing.join(', ') + '.';

        return { valid, checks, missing, message };
    }

    /**
     * Enforce numeric-only 10-digit entry on a mobile input with live feedback.
     */
    function attachMobileValidation(inputEl, errorEl) {
        if (!inputEl) return;

        inputEl.setAttribute('inputmode', 'numeric');
        inputEl.setAttribute('maxlength', '10');
        inputEl.setAttribute('pattern', '[0-9]{10}');

        const showError = (msg) => {
            if (errorEl) {
                errorEl.textContent = msg;
                errorEl.classList.toggle('visible', Boolean(msg));
            }
            inputEl.classList.toggle('input-invalid', Boolean(msg));
            inputEl.classList.toggle('input-valid', !msg && MOBILE_REGEX.test(inputEl.value));
        };

        // Block non-digit keystrokes while preserving navigation/clipboard shortcuts
        inputEl.addEventListener('keydown', (e) => {
            if (e.ctrlKey || e.metaKey || e.altKey) return;
            const allowedKeys = [
                'Backspace', 'Delete', 'Tab', 'Escape', 'Enter',
                'ArrowLeft', 'ArrowRight', 'ArrowUp', 'ArrowDown', 'Home', 'End'
            ];
            if (allowedKeys.includes(e.key)) return;

            if (!/^[0-9]$/.test(e.key)) {
                e.preventDefault();
                showError('Only digits (0–9) are allowed in the mobile number.');
                return;
            }
            const hasSelection = inputEl.selectionStart !== inputEl.selectionEnd;
            if (inputEl.value.length >= 10 && !hasSelection) {
                e.preventDefault();
                showError('Mobile number cannot exceed 10 digits.');
            }
        });

        // Sanitize paste or mobile virtual keyboard input
        inputEl.addEventListener('input', () => {
            const raw = inputEl.value;
            const hadInvalidChars = /[^0-9]/.test(raw);
            const digitsOnly = raw.replace(/\D/g, '').slice(0, 10);
            if (raw !== digitsOnly) {
                inputEl.value = digitsOnly;
            }

            if (hadInvalidChars) {
                showError('Only digits (0–9) are allowed. Non-numeric characters were removed.');
            } else if (digitsOnly.length === 10) {
                showError('');
            } else if (digitsOnly.length > 0) {
                showError(`Enter ${10 - digitsOnly.length} more digit${10 - digitsOnly.length === 1 ? '' : 's'} (10 digits required).`);
            } else {
                showError('');
            }
        });

        inputEl.addEventListener('blur', () => {
            if (!inputEl.value) {
                showError('Mobile number is required (exactly 10 digits).');
                return;
            }
            const result = validateMobile(inputEl.value);
            showError(result.valid ? '' : result.message);
        });
    }

    /**
     * Attach live password requirement checklist & inline validation message.
     *
     * Options:
     *  - dynamicShow (boolean, default false): hide checklist initially, show on
     *    focus/input, and hide again on blur when the field is empty.
     *  - enforceStrength (boolean, default true): when false (e.g. Login page),
     *    shows live checklist indicators & success state without blocking legacy
     *    passwords with complexity error messages on input/blur.
     */
    function attachPasswordValidation(inputEl, errorEl, checklistEl, options) {
        if (!inputEl) return;
        const opts = Object.assign({
            dynamicShow: false,
            enforceStrength: true
        }, options || {});

        const setChecklistVisible = (visible) => {
            if (!checklistEl || !opts.dynamicShow) return;
            const show = Boolean(visible);
            checklistEl.classList.toggle('visible', show);
            checklistEl.hidden = !show;
            checklistEl.style.display = show ? 'grid' : 'none';
            checklistEl.setAttribute('aria-hidden', show ? 'false' : 'true');
        };

        if (checklistEl && opts.dynamicShow) {
            checklistEl.classList.add('password-rules-collapsible');
            setChecklistVisible(false);
        }

        const updateUI = (showMissingText) => {
            const val = inputEl.value;
            const result = validatePassword(val);

            if (checklistEl) {
                Object.keys(result.checks).forEach((ruleKey) => {
                    const item = checklistEl.querySelector(`[data-rule="${ruleKey}"]`);
                    if (!item) return;
                    const met = result.checks[ruleKey];
                    item.classList.toggle('met', met);
                    item.classList.toggle('unmet', !met && val.length > 0);
                    const icon = item.querySelector('i');
                    if (icon) {
                        if (met) {
                            icon.className = 'fa-solid fa-circle-check';
                        } else if (val.length > 0) {
                            icon.className = 'fa-regular fa-circle-xmark';
                        } else {
                            icon.className = 'fa-regular fa-circle';
                        }
                    }
                });
                checklistEl.classList.toggle('all-met', result.valid && val.length > 0);
            }

            if (!opts.enforceStrength) {
                inputEl.classList.toggle('input-valid', result.valid && val.length > 0);
                return result;
            }

            if (val.length === 0) {
                if (errorEl && showMissingText) {
                    errorEl.textContent = 'Password is required.';
                    errorEl.classList.add('visible');
                } else if (errorEl) {
                    errorEl.textContent = '';
                    errorEl.classList.remove('visible');
                }
                inputEl.classList.toggle('input-invalid', Boolean(showMissingText));
                inputEl.classList.remove('input-valid');
                return result;
            }

            if (errorEl) {
                if (!result.valid && showMissingText) {
                    errorEl.textContent = result.message;
                    errorEl.classList.add('visible');
                } else {
                    errorEl.textContent = '';
                    errorEl.classList.remove('visible');
                }
            }
            inputEl.classList.toggle('input-invalid', !result.valid && Boolean(showMissingText));
            inputEl.classList.toggle('input-valid', result.valid);
            return result;
        };

        inputEl.addEventListener('focus', () => {
            setChecklistVisible(true);
            updateUI(false);
        });

        inputEl.addEventListener('input', () => {
            setChecklistVisible(true);
            if (!opts.enforceStrength && errorEl && errorEl.classList.contains('visible')) {
                errorEl.textContent = '';
                errorEl.classList.remove('visible');
                inputEl.classList.remove('input-invalid');
            }
            updateUI(inputEl.value.length > 0);
        });

        inputEl.addEventListener('blur', () => {
            if (inputEl.value.length === 0) {
                setChecklistVisible(false);
            }
            updateUI(true);
        });
    }

    /**
     * Accessible Show/Hide Password toggle.
     */
    function togglePasswordVisibility(inputId, btnId) {
        const input = document.getElementById(inputId);
        const btn = document.getElementById(btnId);
        if (!input || !btn) return;

        const show = input.type === 'password';
        input.type = show ? 'text' : 'password';

        const icon = btn.tagName === 'I' ? btn : btn.querySelector('i');
        if (icon) {
            icon.className = show ? 'fa-solid fa-eye-slash' : 'fa-solid fa-eye';
            if (btn.tagName === 'I') {
                icon.className += ' password-toggle-btn';
            }
        }
        btn.setAttribute('aria-label', show ? 'Hide password' : 'Show password');
        btn.setAttribute('title', show ? 'Hide password' : 'Show password');
        btn.setAttribute('aria-pressed', show ? 'true' : 'false');
    }

    global.WMAuthValidation = {
        MOBILE_REGEX,
        validateMobile,
        validatePassword,
        attachMobileValidation,
        attachPasswordValidation,
        togglePasswordVisibility
    };
})(window);
