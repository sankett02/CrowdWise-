document.addEventListener("DOMContentLoaded", function () {
    // 1. Mobile navigation drawer toggle
    const navToggle = document.getElementById("navToggle");
    const mainNavbar = document.getElementById("mainNavbar");
    if (navToggle && mainNavbar) {
        navToggle.addEventListener("click", function () {
            const open = mainNavbar.classList.toggle("is-open");
            navToggle.setAttribute("aria-expanded", String(open));
        });
    }

    // 2. Password show/hide toggle on login & register
    document.querySelectorAll("[data-toggle-password]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            const targetId = btn.getAttribute("data-toggle-password");
            const input = document.getElementById(targetId);
            if (!input) return;
            const isPassword = input.type === "password";
            input.type = isPassword ? "text" : "password";
            btn.textContent = isPassword ? "Hide" : "Show";
        });
    });

    // 3. Quick-fill demo credentials on login page
    document.querySelectorAll("[data-demo-email]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            const emailInput = document.getElementById("email");
            const passwordInput = document.getElementById("password");
            if (emailInput && passwordInput) {
                emailInput.value = btn.getAttribute("data-demo-email");
                passwordInput.value = btn.getAttribute("data-demo-password");
                emailInput.focus();
            }
        });
    });

    // 4. Quick-date buttons & group size stepper on /plan-visit
    document.querySelectorAll("[data-quick-date]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            const dateInput = document.getElementById("visitDate");
            if (dateInput) {
                dateInput.value = btn.getAttribute("data-quick-date");
            }
        });
    });

    document.querySelectorAll("[data-step-target]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            const input = document.getElementById(btn.getAttribute("data-step-target"));
            if (!input) return;
            const delta = parseInt(btn.getAttribute("data-step-delta"), 10) || 0;
            const min = parseInt(input.min || "1", 10);
            const max = parseInt(input.max || "100", 10);
            const current = parseInt(input.value || String(min), 10);
            const next = Math.min(max, Math.max(min, (isNaN(current) ? min : current) + delta));
            input.value = String(next);
        });
    });

    // 5. Dismissible notices
    document.querySelectorAll("[data-alert-close]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            const notice = btn.closest(".notice");
            if (notice) {
                notice.remove();
            }
        });
    });

    // 6. Admin tabs
    const tabButtons = document.querySelectorAll("[data-tab-target]");
    if (tabButtons.length > 0) {
        tabButtons.forEach(function (btn) {
            btn.addEventListener("click", function () {
                const targetSelector = btn.getAttribute("data-tab-target");
                tabButtons.forEach(function (b) {
                    b.classList.remove("is-active");
                    b.setAttribute("aria-selected", "false");
                });
                document.querySelectorAll(".tab-panel").forEach(function (panel) {
                    panel.classList.remove("is-active");
                });
                btn.classList.add("is-active");
                btn.setAttribute("aria-selected", "true");
                const targetPanel = document.querySelector(targetSelector);
                if (targetPanel) {
                    targetPanel.classList.add("is-active");
                }
            });
        });
    }

    // 7. Image preview + client-side 5MB check in Live Crowd Report modal
    const photoInput = document.getElementById("reportPhotoInput");
    const previewContainer = document.getElementById("photoPreviewContainer");
    const previewImg = document.getElementById("photoPreviewImg");
    const photoError = document.getElementById("photoClientError");

    if (photoInput && previewContainer && previewImg) {
        photoInput.addEventListener("change", function () {
            if (photoError) {
                photoError.classList.add("d-none");
                photoError.textContent = "";
            }
            const file = photoInput.files && photoInput.files[0];
            if (!file) {
                previewContainer.classList.add("d-none");
                previewImg.src = "";
                return;
            }
            if (file.size > 5 * 1024 * 1024) {
                if (photoError) {
                    photoError.textContent = "Selected file exceeds 5 MB. Please choose a smaller image.";
                    photoError.classList.remove("d-none");
                }
                photoInput.value = "";
                previewContainer.classList.add("d-none");
                return;
            }
            const reader = new FileReader();
            reader.onload = function (e) {
                previewImg.src = e.target.result;
                previewContainer.classList.remove("d-none");
            };
            reader.readAsDataURL(file);
        });
    }

    // 8. Required GPS capture via navigator.geolocation with coarse fallback for on-site verification
    const gpsBtn = document.getElementById("captureGpsBtn");
    const latInput = document.getElementById("userLatInput");
    const lngInput = document.getElementById("userLngInput");
    const gpsStatus = document.getElementById("gpsStatusText");
    const reportModal = document.getElementById("liveReportModal");
    const reportForm = reportModal ? reportModal.querySelector("form") : null;

    function setGpsMessage(text, toneClass) {
        if (!gpsStatus) return;
        gpsStatus.textContent = "";
        const span = document.createElement("span");
        span.className = toneClass;
        span.textContent = text;
        gpsStatus.appendChild(span);
    }

    function captureGps(showPrompt) {
        const isLocalhost = location.hostname === "localhost" || location.hostname === "127.0.0.1";
        if (!window.isSecureContext && !isLocalhost) {
            if (showPrompt) {
                setGpsMessage("GPS verification requires HTTPS or localhost.", "text-danger fw-semibold");
            }
            return;
        }
        if (!navigator.geolocation || !latInput || !lngInput || !gpsStatus) {
            if (showPrompt) {
                setGpsMessage("Geolocation is not supported by your browser.", "text-danger fw-semibold");
            }
            return;
        }
        if (showPrompt) {
            setGpsMessage("Detecting your coordinates...", "text-muted");
        }

        function onSuccess(position) {
            latInput.value = position.coords.latitude.toFixed(6);
            lngInput.value = position.coords.longitude.toFixed(6);
            setGpsMessage(
                "GPS coordinates attached (" + latInput.value + ", " + lngInput.value + "). Server will verify if within 2 km.",
                "text-success fw-semibold"
            );
        }

        function onFinalError(err) {
            if (!showPrompt) return;
            const msg = err && err.code === 1
                ? "Location permission denied. Enable browser location access to submit a live report."
                : "Unable to detect location (GPS timed out or unavailable). Enable GPS/Wi-Fi and click Verify GPS location.";
            setGpsMessage(msg, "text-danger fw-semibold");
        }

        navigator.geolocation.getCurrentPosition(
            onSuccess,
            function (err) {
                // Skip fallback when user explicitly denied permission (code 1)
                if (err && err.code === 1) {
                    onFinalError(err);
                    return;
                }
                navigator.geolocation.getCurrentPosition(
                    onSuccess,
                    onFinalError,
                    { enableHighAccuracy: false, timeout: 10000, maximumAge: 300000 }
                );
            },
            { enableHighAccuracy: true, timeout: 8000, maximumAge: 60000 }
        );
    }

    if (gpsBtn) {
        gpsBtn.addEventListener("click", function () {
            captureGps(true);
        });
    }

    if (reportForm && latInput && lngInput) {
        reportForm.addEventListener("submit", function (e) {
            if (!latInput.value || !lngInput.value) {
                e.preventDefault();
                setGpsMessage("GPS location is required. Detecting location or click 'Verify GPS location' first.", "text-danger fw-semibold");
                captureGps(true);
            }
        });
    }

    // 9. Accessible overlay sheet for live crowd reporting
    function openModal(modal) {
        if (!modal) return;
        modal.classList.add("is-open");
        modal.setAttribute("aria-hidden", "false");
        document.body.style.overflow = "hidden";
        if (latInput && !latInput.value) {
            captureGps(false);
        }
    }

    function closeModal(modal) {
        if (!modal) return;
        modal.classList.remove("is-open");
        modal.setAttribute("aria-hidden", "true");
        document.body.style.overflow = "";
    }

    document.querySelectorAll("[data-modal-open]").forEach(function (trigger) {
        trigger.addEventListener("click", function () {
            const modal = document.querySelector(trigger.getAttribute("data-modal-open"));
            openModal(modal);
        });
    });

    document.querySelectorAll("[data-modal-close]").forEach(function (closer) {
        closer.addEventListener("click", function () {
            closeModal(closer.closest(".sheet-overlay"));
        });
    });

    if (reportModal) {
        reportModal.addEventListener("click", function (e) {
            if (e.target === reportModal) {
                closeModal(reportModal);
            }
        });
        document.addEventListener("keydown", function (e) {
            if (e.key === "Escape" && reportModal.classList.contains("is-open")) {
                closeModal(reportModal);
            }
        });
    }
});
