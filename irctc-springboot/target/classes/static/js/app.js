// ===== IRCTC Spring Boot Frontend =====
// Single Page Application with proper initialization

(function() {
    'use strict';

    // ===== STATE =====
    let currentUser = null;
    let selectedTrain = null;
    let bookingData = {
        trainId: null, classType: '', quota: '', journeyDate: '',
        fromStation: '', toStation: '', mealOption: '', berthPreference: '',
        insuranceOpted: false, wheelchairRequested: false, extraBlanketRequested: false,
        passengers: [], seatNumbers: [], statuses: [],
        departureTime: '', arrivalTime: '', totalFare: 0
    };
    let currentPassengerIndex = 0;
    let captchaValue = '';
    let allTrains = [];
    let passengerCountTotal = 1;

    const API_BASE = window.location.origin + '/api';

    // ===== NAVIGATION =====
    function showScreen(screenId) {
        document.querySelectorAll('.screen').forEach(s => s.classList.remove('active'));
        const screen = document.getElementById(screenId);
        if (screen) screen.classList.add('active');
        window.scrollTo(0, 0);
    }

    // ===== TOAST =====
    function showToast(message, type) {
        const toast = document.getElementById('toast');
        const toastMessage = document.getElementById('toast-message');
        if (!toast || !toastMessage) return;
        toastMessage.textContent = message;
        toast.classList.remove('hidden');
        toast.style.background = type === 'error' ? '#dc143c' : type === 'success' ? '#228b22' : '#343a40';
        setTimeout(() => toast.classList.add('hidden'), 3000);
    }

    // ===== API =====
    async function apiCall(endpoint, method, body, extraHeaders) {
        const url = API_BASE + endpoint;
        const options = {
            method: method || 'GET',
            headers: {
                'Content-Type': 'application/json',
                ...(extraHeaders || {})
            }
        };
        if (body) options.body = JSON.stringify(body);

        try {
            const response = await fetch(url, options);
            const data = await response.json().catch(() => ({}));
            if (!response.ok) {
                throw new Error(data.message || 'HTTP ' + response.status);
            }
            return data;
        } catch (error) {
            console.error('API Error [' + endpoint + ']:', error);
            throw error;
        }
    }

    // ===== SPLASH =====
    function initSplash() {
        setTimeout(() => {
            showScreen('login-screen');
            refreshCaptcha();
        }, 2500);
    }

    // ===== CAPTCHA =====
    async function refreshCaptcha() {
        try {
            const data = await apiCall('/captcha', 'POST');
            captchaValue = data.captcha || '';
        } catch (e) {
            const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
            let c = '';
            for (let i = 0; i < 5; i++) c += chars.charAt(Math.floor(Math.random() * chars.length));
            captchaValue = c;
        }
        const display = document.getElementById('captcha-display');
        if (display) display.textContent = captchaValue;
    }

    // ===== LOGIN =====
    async function handleLogin(e) {
        e.preventDefault();
        const userId = document.getElementById('login-userid').value.trim();
        const password = document.getElementById('login-password').value;
        const captcha = document.getElementById('login-captcha').value.trim();

        if (!userId || !password) { showToast('Please fill all fields!', 'error'); return; }

        try {
            const data = await apiCall('/login', 'POST', { userId, password, captcha });
            if (data.success) {
                currentUser = { userId: data.userId, name: data.name };
                const userDisplay = document.getElementById('user-display');
                if (userDisplay) userDisplay.textContent = 'Welcome, ' + data.name;
                showToast(data.message, 'success');
                showScreen('dashboard-screen');
            } else {
                showToast(data.message || 'Login failed', 'error');
                refreshCaptcha();
            }
        } catch (error) {
            showToast(error.message || 'Login failed!', 'error');
            refreshCaptcha();
        }
    }

    // ===== REGISTER =====
    async function handleRegister(e) {
        e.preventDefault();
        const userId = document.getElementById('reg-userid').value.trim();
        const name = document.getElementById('reg-name').value.trim();
        const email = document.getElementById('reg-email').value.trim();
        const phone = document.getElementById('reg-phone').value.trim();
        const password = document.getElementById('reg-password').value;
        const confirmPassword = document.getElementById('reg-confirm').value;

        if (!userId || !name || !password) { showToast('Please fill required fields!', 'error'); return; }
        if (password !== confirmPassword) { showToast('Passwords do not match!', 'error'); return; }
        if (password.length < 6) { showToast('Password must be at least 6 characters!', 'error'); return; }

        try {
            const data = await apiCall('/register', 'POST', { userId, password, confirmPassword, name, email, phone });
            showToast(data.message, 'success');
            showScreen('login-screen');
        } catch (error) {
            showToast(error.message || 'Registration failed!', 'error');
        }
    }

    async function generateUserId() {
        try {
            const data = await apiCall('/generate-userid');
            const field = document.getElementById('reg-userid');
            if (field && data.userId) field.value = data.userId;
        } catch (e) {
            const field = document.getElementById('reg-userid');
            if (field) field.value = 'USER' + (1000 + Math.floor(Math.random() * 9000));
        }
    }

    // ===== DASHBOARD =====
    function initDashboard() {
        document.querySelectorAll('.menu-card').forEach(card => {
            card.addEventListener('click', function() {
                const page = this.getAttribute('data-page');
                if (!page) return;
                if (page === 'logout') {
                    currentUser = null;
                    showScreen('login-screen');
                    showToast('Logged out successfully', 'success');
                    return;
                }
                showScreen(page + '-screen');
                if (page === 'booking') initBooking();
                if (page === 'schedule') initSchedule();
                if (page === 'profile') loadProfile();
            });
        });

        const logoutBtn = document.getElementById('logout-btn');
        if (logoutBtn) {
            logoutBtn.addEventListener('click', function() {
                currentUser = null;
                showScreen('login-screen');
                showToast('Logged out successfully', 'success');
            });
        }
    }

    // ===== BACK BUTTONS =====
    function initBackButtons() {
        document.querySelectorAll('.back-btn').forEach(btn => {
            btn.addEventListener('click', function() {
                showScreen('dashboard-screen');
            });
        });
    }

    // ===== BOOKING =====
    async function initBooking() {
        const today = new Date().toISOString().split('T')[0];
        const dateField = document.getElementById('booking-date');
        if (dateField) dateField.value = today;

        // Load stations
        try {
            const stations = await apiCall('/stations');
            const datalist = document.getElementById('stations-list');
            if (datalist && stations) {
                datalist.innerHTML = stations.map(s => '<option value="' + s + '">').join('');
            }
        } catch (e) {
            console.error('Stations load failed', e);
        }

        // Reset
        const results = document.getElementById('train-results');
        const details = document.getElementById('booking-details');
        if (results) results.classList.add('hidden');
        if (details) details.classList.add('hidden');

        const fromField = document.getElementById('from-station');
        const toField = document.getElementById('to-station');
        if (fromField) fromField.value = '';
        if (toField) toField.value = '';
        selectedTrain = null;
    }

    async function findTrains() {
        const from = document.getElementById('from-station').value.trim();
        const to = document.getElementById('to-station').value.trim();
        const date = document.getElementById('booking-date').value;

        if (!from || !to || !date) { showToast('Please fill all fields!', 'error'); return; }
        if (from === to) { showToast('Source and destination cannot be same!', 'error'); return; }

        try {
            const data = await apiCall('/trains/search', 'POST', { fromStation: from, toStation: to, journeyDate: date });
            if (data.success && data.trains && data.trains.length > 0) {
                allTrains = data.trains;
                displayTrains(data.trains, date);
            } else {
                showToast('No trains found for this route!', 'error');
            }
        } catch (error) {
            showToast(error.message || 'Search failed!', 'error');
        }
    }

    function displayTrains(trains, date) {
        const container = document.getElementById('trains-list');
        if (!container) return;

        container.innerHTML = trains.map((train, index) => {
            return '<div class="train-item" data-index="' + index + '">' +
                '<input type="radio" name="train-select" value="' + train.trainId + '" id="train-' + index + '">' +
                '<label for="train-' + index + '" style="flex:1;cursor:pointer;margin-left:10px;">' +
                '<div class="train-info">' +
                '<h4>' + train.trainName + ' (' + train.trainNumber + ')</h4>' +
                '<p>Departure: ' + train.departureTime + ' | Distance: ' + train.totalDistance + ' km</p>' +
                '</div></label></div>';
        }).join('');

        document.getElementById('train-results').classList.remove('hidden');
        document.getElementById('booking-details').classList.remove('hidden');

        document.querySelectorAll('.train-item').forEach(item => {
            item.addEventListener('click', function() {
                document.querySelectorAll('.train-item').forEach(i => i.classList.remove('selected'));
                this.classList.add('selected');
                const radio = this.querySelector('input[type="radio"]');
                if (radio) radio.checked = true;
                const idx = parseInt(this.getAttribute('data-index'));
                selectedTrain = allTrains[idx];
                updateAvailability();
            });
        });
    }

    async function updateAvailability() {
        if (!selectedTrain) return;
        const classType = document.getElementById('class-type').value;
        const date = document.getElementById('booking-date').value;
        const formattedDate = formatDate(date);

        try {
            const data = await apiCall('/trains/' + selectedTrain.trainId + '/availability?classType=' + encodeURIComponent(classType) + '&journeyDate=' + encodeURIComponent(formattedDate));
            const infoBox = document.getElementById('availability-info');
            if (!infoBox) return;

            let statusClass = 'success';
            if (data.status && (data.status.startsWith('WL') || data.status === 'REGRET')) statusClass = 'error';
            else if (data.status && data.status.startsWith('RAC')) statusClass = '';

            infoBox.className = 'info-box ' + statusClass;
            infoBox.innerHTML = '<strong>Status: ' + (data.status || 'N/A') + '</strong><br>Confirmation Probability: ' + (data.probability || 'N/A');
        } catch (e) {
            console.error('Availability check failed', e);
        }
    }

    function formatDate(dateStr) {
        const date = new Date(dateStr);
        const months = ['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec'];
        return String(date.getDate()).padStart(2,'0') + '-' + months[date.getMonth()] + '-' + date.getFullYear();
    }

    function proceedToBooking() {
        if (!selectedTrain) { showToast('Please select a train!', 'error'); return; }

        const countField = document.getElementById('passenger-count');
        const count = countField ? parseInt(countField.value) : 1;
        if (count < 1 || count > 6) { showToast('Invalid passenger count (1-6)!', 'error'); return; }

        const statusEl = document.getElementById('availability-info');
        if (statusEl && statusEl.textContent.includes('REGRET')) {
            showToast('Train is full! Cannot proceed.', 'error');
            return;
        }

        bookingData = {
            trainId: selectedTrain.trainId,
            classType: document.getElementById('class-type').value,
            quota: document.getElementById('quota-type').value,
            journeyDate: formatDate(document.getElementById('booking-date').value),
            fromStation: document.getElementById('from-station').value,
            toStation: document.getElementById('to-station').value,
            mealOption: document.getElementById('meal-option').value,
            berthPreference: document.getElementById('berth-pref').value,
            insuranceOpted: document.getElementById('insurance-check').checked,
            wheelchairRequested: document.getElementById('wheelchair-check').checked,
            extraBlanketRequested: document.getElementById('blanket-check').checked,
            passengers: [], seatNumbers: [], statuses: [],
            departureTime: selectedTrain.departureTime,
            arrivalTime: '', totalFare: 0
        };

        passengerCountTotal = count;
        currentPassengerIndex = 0;
        renderPassengerForms(count);
        showScreen('passenger-screen');
    }

    // ===== PASSENGER FORMS =====
    function renderPassengerForms(count) {
        const container = document.getElementById('passenger-forms');
        if (!container) return;
        container.innerHTML = '';

        for (let i = 0; i < count; i++) {
            const div = document.createElement('div');
            div.className = 'passenger-form';
            div.id = 'passenger-form-' + i;
            div.style.display = i === 0 ? 'block' : 'none';
            div.innerHTML =
                '<h3><i class="fas fa-user"></i> Passenger ' + (i + 1) + ' of ' + count + '</h3>' +
                '<div class="form-row two-col">' +
                '<div class="form-group"><label>Full Name *</label><input type="text" id="p-name-' + i + '" placeholder="Enter full name" required></div>' +
                '<div class="form-group"><label>Age *</label><input type="number" id="p-age-' + i + '" min="1" max="120" placeholder="Age" required></div>' +
                '</div>' +
                '<div class="form-row two-col">' +
                '<div class="form-group"><label>Gender *</label><select id="p-gender-' + i + '"><option value="Male">Male</option><option value="Female">Female</option><option value="Other">Other</option><option value="Transgender">Transgender</option></select></div>' +
                '<div class="form-group"><label>Contact Number *</label><input type="tel" id="p-contact-' + i + '" placeholder="10 digit number" pattern="[0-9]{10}" required></div>' +
                '</div>' +
                '<div class="checkbox-group"><label class="checkbox-label"><input type="checkbox" id="p-disabled-' + i + '"><span>Divyangjan (50% concession)</span></label></div>';
            container.appendChild(div);
        }
        updatePassengerNav(count);
    }

    function updatePassengerNav(count) {
        const prevBtn = document.getElementById('prev-passenger-btn');
        const nextBtn = document.getElementById('next-passenger-btn');
        if (prevBtn) prevBtn.classList.toggle('hidden', currentPassengerIndex === 0);
        if (nextBtn) nextBtn.textContent = currentPassengerIndex === count - 1 ? 'Proceed to Payment' : 'Next Passenger';
    }

    function nextPassenger() {
        const name = document.getElementById('p-name-' + currentPassengerIndex).value.trim();
        const age = parseInt(document.getElementById('p-age-' + currentPassengerIndex).value);
        const contact = document.getElementById('p-contact-' + currentPassengerIndex).value.trim();

        if (!name) { showToast('Please enter passenger name!', 'error'); return; }
        if (!age || age < 1 || age > 120) { showToast('Invalid age (1-120)!', 'error'); return; }
        if (!contact || !contact.match(/^\d{10}$/)) { showToast('Invalid contact number (10 digits)!', 'error'); return; }

        bookingData.passengers.push({
            name: name,
            age: age,
            gender: document.getElementById('p-gender-' + currentPassengerIndex).value,
            contact: contact,
            disabled: document.getElementById('p-disabled-' + currentPassengerIndex).checked
        });

        if (currentPassengerIndex < passengerCountTotal - 1) {
            document.getElementById('passenger-form-' + currentPassengerIndex).style.display = 'none';
            currentPassengerIndex++;
            document.getElementById('passenger-form-' + currentPassengerIndex).style.display = 'block';
            updatePassengerNav(passengerCountTotal);
        } else {
            showPaymentScreen();
        }
    }

    function prevPassenger() {
        if (currentPassengerIndex > 0) {
            document.getElementById('passenger-form-' + currentPassengerIndex).style.display = 'none';
            currentPassengerIndex--;
            bookingData.passengers.pop();
            document.getElementById('passenger-form-' + currentPassengerIndex).style.display = 'block';
            updatePassengerNav(passengerCountTotal);
        }
    }

    // ===== PAYMENT =====
    function showPaymentScreen() {
        let summaryHTML = '<p><strong>Train:</strong> ' + selectedTrain.trainName + ' (' + selectedTrain.trainNumber + ')</p>' +
            '<p><strong>Route:</strong> ' + bookingData.fromStation + ' to ' + bookingData.toStation + '</p>' +
            '<p><strong>Date:</strong> ' + bookingData.journeyDate + ' | <strong>Class:</strong> ' + bookingData.classType + '</p>' +
            '<hr style="margin:0.5rem 0;"><p><strong>Passengers:</strong></p>';

        let totalFare = 0;
        bookingData.passengers.forEach((p, i) => {
            const rate = bookingData.classType.includes('AC') ? selectedTrain.acFarePerKm :
                bookingData.classType.includes('Sleeper') ? selectedTrain.sleeperFarePerKm : selectedTrain.generalFarePerKm;
            let fare = selectedTrain.totalDistance * rate;
            if (bookingData.classType.includes('AC') && fare < 500) fare = 500;
            else if (bookingData.classType.includes('Sleeper') && fare < 200) fare = 200;
            else if (fare < 50) fare = 50;

            if (p.age < 5) fare = 0;
            else if (p.disabled) fare *= bookingData.classType.includes('AC') ? 0.5 : 0.25;

            totalFare += fare;
            summaryHTML += '<p>' + (i + 1) + '. ' + p.name + ' (' + p.age + ' yrs) - Rs ' + Math.round(fare) + '</p>';
        });

        if (bookingData.mealOption && bookingData.mealOption.includes('Rs')) {
            const match = bookingData.mealOption.match(/Rs\s*(\d+)/);
            if (match) {
                const mealTotal = parseInt(match[1]) * bookingData.passengers.length;
                totalFare += mealTotal;
                summaryHTML += '<p>Meal Charges: Rs ' + mealTotal + '</p>';
            }
        }

        if (bookingData.insuranceOpted) {
            const ins = 0.50 * bookingData.passengers.length;
            totalFare += ins;
            summaryHTML += '<p>Insurance: Rs ' + ins.toFixed(2) + '</p>';
        }

        if (bookingData.wheelchairRequested) {
            totalFare += 50;
            summaryHTML += '<p>Wheelchair: Rs 50</p>';
        }

        bookingData.totalFare = totalFare;
        const summaryEl = document.getElementById('payment-summary');
        const totalEl = document.getElementById('total-amount-display');
        if (summaryEl) summaryEl.innerHTML = summaryHTML;
        if (totalEl) totalEl.textContent = 'Rs ' + totalFare.toFixed(2);

        showScreen('payment-screen');
    }

    async function confirmPayment() {
        const paymentMethod = document.getElementById('payment-method').value;
        const paymentDetails = document.getElementById('payment-details').value.trim();

        if (!paymentDetails) { showToast('Please enter payment details!', 'error'); return; }

        try {
            const requestBody = {
                trainId: bookingData.trainId,
                classType: bookingData.classType,
                quota: bookingData.quota,
                journeyDate: bookingData.journeyDate,
                fromStation: bookingData.fromStation,
                toStation: bookingData.toStation,
                mealOption: bookingData.mealOption,
                berthPreference: bookingData.berthPreference,
                insuranceOpted: bookingData.insuranceOpted,
                wheelchairRequested: bookingData.wheelchairRequested,
                extraBlanketRequested: bookingData.extraBlanketRequested,
                passengers: bookingData.passengers
            };

            const data = await apiCall('/booking', 'POST', requestBody, { 'X-User-Id': currentUser.userId });
            if (data.success) {
                showToast('Booking confirmed! PNR: ' + data.pnr, 'success');
                showTicket(data.pnr);
            } else {
                showToast(data.message || 'Booking failed', 'error');
            }
        } catch (error) {
            showToast(error.message || 'Booking failed!', 'error');
        }
    }

    // ===== TICKET =====
    async function showTicket(pnr) {
        try {
            const data = await apiCall('/booking/' + pnr);
            if (!data.success) { showToast('Failed to load ticket', 'error'); return; }

            const b = data.booking;
            const p = data.passengers || [];

            let ticketText = '===============================================\n' +
                '     INDIAN RAILWAYS - ELECTRONIC TICKET\n' +
                '===============================================\n' +
                '  PNR Number    : ' + b.pnr + '\n' +
                '  Train         : ' + (b.trainName || '') + ' (' + (b.trainNumber || '') + ')\n' +
                '  Journey Date  : ' + (b.journeyDate || '') + '\n' +
                '  From          : ' + (b.fromStation || '') + ' (' + (b.departureTime || '') + ')\n' +
                '  To            : ' + (b.toStation || '') + ' (' + (b.arrivalTime || '') + ')\n' +
                '  Class         : ' + (b.classType || '') + '\n' +
                '  Quota         : ' + (b.quota || '') + '\n' +
                '  Meal          : ' + (b.mealOption || 'No Meal') + '\n' +
                '  Berth Pref.   : ' + (b.berthPreference || 'No Preference') + '\n' +
                '  Insurance     : ' + (b.insuranceOpted ? 'Yes' : 'No') + '\n' +
                '===============================================\n' +
                '  PASSENGER DETAILS:\n' +
                '===============================================\n';

            p.forEach((pass, i) => {
                ticketText += '  ' + (i + 1) + '. ' + pass.name + '\n' +
                    '     Age: ' + pass.age + ' | Gender: ' + pass.gender + '\n' +
                    '     Contact: ' + pass.contact + '\n' +
                    '     Status: ' + pass.seatStatus + '\n';
                if (pass.disabled) ticketText += '     * Divyangjan concession applied\n';
            });

            ticketText += '===============================================\n' +
                '  TOTAL AMOUNT PAID: Rs ' + (b.totalAmount || 0).toFixed(2) + '\n' +
                '===============================================';

            const contentEl = document.getElementById('ticket-content');
            if (contentEl) contentEl.textContent = ticketText;
            showScreen('ticket-screen');
        } catch (e) {
            showToast('Failed to load ticket!', 'error');
        }
    }

    // ===== PNR STATUS =====
    async function checkPnr() {
        const pnr = document.getElementById('pnr-input').value.trim();
        if (!pnr) { showToast('Please enter PNR number!', 'error'); return; }

        try {
            const data = await apiCall('/booking/' + pnr);
            const resultDiv = document.getElementById('pnr-result');
            if (!resultDiv) return;

            if (data.success) {
                const b = data.booking;
                const passengers = data.passengers || [];
                let text = '===============================================\n' +
                    '           PNR STATUS ENQUIRY RESULT\n' +
                    '===============================================\n\n' +
                    '  PNR        : ' + pnr + '\n' +
                    '  Train      : ' + (b.trainName || '') + ' (' + (b.trainNumber || '') + ')\n' +
                    '  Date       : ' + (b.journeyDate || '') + '\n' +
                    '  Route      : ' + (b.fromStation || '') + ' to ' + (b.toStation || '') + '\n' +
                    '  Class      : ' + (b.classType || '') + '\n' +
                    '  Quota      : ' + (b.quota || '') + '\n' +
                    '  Status     : ' + (b.status || '') + '\n' +
                    '  Amount     : Rs ' + (b.totalAmount || 0) + '\n' +
                    '===============================================\n' +
                    '  PASSENGERS:\n';
                passengers.forEach((pass, i) => {
                    text += '  ' + (i + 1) + '. ' + pass.name + ' (' + pass.age + ') - ' + pass.seatStatus + '\n';
                });
                text += '===============================================';
                resultDiv.textContent = text;
                resultDiv.style.color = '#19375f';
            } else {
                resultDiv.textContent = 'PNR NOT FOUND!\n\nPlease check your PNR number and try again.';
                resultDiv.style.color = '#dc143c';
            }
            resultDiv.classList.remove('hidden');
        } catch (error) {
            showToast('PNR check failed!', 'error');
        }
    }

    // ===== CANCEL =====
    async function searchCancel() {
        const pnr = document.getElementById('cancel-pnr-input').value.trim();
        if (!pnr) { showToast('Please enter PNR number!', 'error'); return; }
        if (!currentUser) { showToast('Please login first!', 'error'); return; }

        try {
            const data = await apiCall('/booking/' + pnr);
            const detailsDiv = document.getElementById('cancel-details');
            if (!detailsDiv) return;

            if (data.success && data.booking && data.booking.userId === currentUser.userId) {
                const b = data.booking;
                const refund = (b.totalAmount || 0) - 60;
                detailsDiv.innerHTML =
                    '<div style="color:#228b22;margin-bottom:1rem;"><h4><i class="fas fa-check-circle"></i> Ticket Found!</h4></div>' +
                    '<p><strong>PNR:</strong> ' + pnr + '</p>' +
                    '<p><strong>Train:</strong> ' + (b.trainName || '') + '</p>' +
                    '<p><strong>Date:</strong> ' + (b.journeyDate || '') + '</p>' +
                    '<p><strong>Amount Paid:</strong> Rs ' + (b.totalAmount || 0) + '</p>' +
                    '<p><strong>Refund Amount:</strong> Rs ' + refund.toFixed(2) + ' (Rs 60 cancellation fee)</p>' +
                    '<hr style="margin:1rem 0;">' +
                    '<button id="confirm-cancel-btn" class="btn btn-danger btn-full"><i class="fas fa-times-circle"></i> CONFIRM CANCELLATION</button>';

                document.getElementById('confirm-cancel-btn').addEventListener('click', async function() {
                    if (!confirm('Are you sure you want to cancel this ticket?')) return;
                    try {
                        await apiCall('/booking/' + pnr, 'DELETE', null, { 'X-User-Id': currentUser.userId });
                        showToast('Ticket cancelled successfully!', 'success');
                        showScreen('dashboard-screen');
                    } catch (error) {
                        showToast(error.message || 'Cancellation failed!', 'error');
                    }
                });
            } else {
                detailsDiv.innerHTML = '<div style="color:#dc143c;"><h4><i class="fas fa-times-circle"></i> PNR not found or not authorized!</h4></div>';
            }
            detailsDiv.classList.remove('hidden');
        } catch (error) {
            showToast('Search failed!', 'error');
        }
    }

    // ===== SCHEDULE =====
    async function initSchedule() {
        try {
            const trains = await apiCall('/trains');
            const select = document.getElementById('schedule-train-select');
            if (select && trains) {
                select.innerHTML = trains.map(t => '<option value="' + t.trainId + '">' + t.trainName + ' (' + t.trainNumber + ')</option>').join('');
            }
        } catch (e) {
            console.error('Failed to load trains', e);
        }
    }

    async function viewSchedule() {
        const trainId = document.getElementById('schedule-train-select').value;
        try {
            const routes = await apiCall('/trains/' + trainId + '/schedule');
            const resultDiv = document.getElementById('schedule-result');
            if (!resultDiv) return;

            let text = 'Train Schedule\n===============================================\n';
            text += '#    Station              Distance   Time\n';
            text += '-----------------------------------------------\n';
            routes.forEach(r => {
                const mins = Math.floor((r.distanceFromStart / 60) * 60);
                const h = String(Math.floor(mins / 60)).padStart(2, '0');
                const m = String(mins % 60).padStart(2, '0');
                text += String(r.stationOrder).padEnd(5) + ' ' +
                    String(r.stationName).padEnd(20) + ' ' +
                    String(r.distanceFromStart).padEnd(10) + ' ' + h + ':' + m + '\n';
            });
            resultDiv.textContent = text;
            resultDiv.classList.remove('hidden');
        } catch (error) {
            showToast('Failed to load schedule!', 'error');
        }
    }

    // ===== PROFILE =====
    async function loadProfile() {
        if (!currentUser) { showToast('Please login first!', 'error'); return; }

        try {
            const data = await apiCall('/user/profile', 'GET', null, { 'X-User-Id': currentUser.userId });
            const user = data.user;
            const infoEl = document.getElementById('profile-info');
            if (infoEl && user) {
                infoEl.innerHTML =
                    '<p><strong>User ID:</strong> ' + (user.userId || '') + '</p>' +
                    '<p><strong>Name:</strong> ' + (user.name || '') + '</p>' +
                    '<p><strong>Email:</strong> ' + (user.email || 'N/A') + '</p>' +
                    '<p><strong>Phone:</strong> ' + (user.phone || 'N/A') + '</p>' +
                    '<p><strong>Member Since:</strong> ' + (user.createdAt ? new Date(user.createdAt).toLocaleDateString() : 'N/A') + '</p>';
            }

            const bookingsData = await apiCall('/user/bookings', 'GET', null, { 'X-User-Id': currentUser.userId });
            const container = document.getElementById('profile-bookings');
            if (!container) return;

            if (bookingsData.success && bookingsData.bookings && bookingsData.bookings.length > 0) {
                container.innerHTML = bookingsData.bookings.map(b =>
                    '<div class="booking-item">' +
                    '<div><h4>' + b.pnr + '</h4><p>' + (b.trainName || '') + ' | ' + (b.fromStation || '') + ' to ' + (b.toStation || '') + '</p><p>' + (b.journeyDate || '') + ' | ' + (b.classType || '') + '</p></div>' +
                    '<div style="text-align:right;"><strong>Rs ' + (b.totalAmount || 0) + '</strong><p style="color:' + (b.status === 'CONFIRMED' ? '#228b22' : '#dc143c') + ';">' + (b.status || '') + '</p></div>' +
                    '</div>'
                ).join('');
            } else {
                container.innerHTML = '<div class="booking-item"><p>No bookings found.</p></div>';
            }
        } catch (error) {
            showToast('Failed to load profile!', 'error');
        }
    }

    // ===== INITIALIZATION =====
    function init() {
        // Attach all event listeners here after DOM is ready

        // Login
        const loginForm = document.getElementById('login-form');
        if (loginForm) loginForm.addEventListener('submit', handleLogin);

        const refreshCaptchaBtn = document.getElementById('refresh-captcha');
        if (refreshCaptchaBtn) refreshCaptchaBtn.addEventListener('click', refreshCaptcha);

        // Register
        const registerForm = document.getElementById('register-form');
        if (registerForm) registerForm.addEventListener('submit', handleRegister);

        const generateIdBtn = document.getElementById('generate-id');
        if (generateIdBtn) generateIdBtn.addEventListener('click', generateUserId);

        const showRegister = document.getElementById('show-register');
        if (showRegister) showRegister.addEventListener('click', function(e) { e.preventDefault(); showScreen('register-screen'); });

        const showLogin = document.getElementById('show-login');
        if (showLogin) showLogin.addEventListener('click', function(e) { e.preventDefault(); showScreen('login-screen'); });

        // Dashboard
        initDashboard();
        initBackButtons();

        // Booking
        const findTrainsBtn = document.getElementById('find-trains-btn');
        if (findTrainsBtn) findTrainsBtn.addEventListener('click', findTrains);

        const classTypeSelect = document.getElementById('class-type');
        if (classTypeSelect) classTypeSelect.addEventListener('change', updateAvailability);

        const proceedBtn = document.getElementById('proceed-booking-btn');
        if (proceedBtn) proceedBtn.addEventListener('click', proceedToBooking);

        // Passenger
        const nextPassengerBtn = document.getElementById('next-passenger-btn');
        if (nextPassengerBtn) nextPassengerBtn.addEventListener('click', nextPassenger);

        const prevPassengerBtn = document.getElementById('prev-passenger-btn');
        if (prevPassengerBtn) prevPassengerBtn.addEventListener('click', prevPassenger);

        // Payment
        const payConfirmBtn = document.getElementById('pay-confirm-btn');
        if (payConfirmBtn) payConfirmBtn.addEventListener('click', confirmPayment);

        // Ticket
        const bookAnotherBtn = document.getElementById('book-another-btn');
        if (bookAnotherBtn) bookAnotherBtn.addEventListener('click', function() { showScreen('booking-screen'); initBooking(); });

        const ticketDashBtn = document.getElementById('ticket-dashboard-btn');
        if (ticketDashBtn) ticketDashBtn.addEventListener('click', function() { showScreen('dashboard-screen'); });

        // PNR
        const checkPnrBtn = document.getElementById('check-pnr-btn');
        if (checkPnrBtn) checkPnrBtn.addEventListener('click', checkPnr);

        // Cancel
        const searchCancelBtn = document.getElementById('search-cancel-btn');
        if (searchCancelBtn) searchCancelBtn.addEventListener('click', searchCancel);

        // Schedule
        const viewScheduleBtn = document.getElementById('view-schedule-btn');
        if (viewScheduleBtn) viewScheduleBtn.addEventListener('click', viewSchedule);

        // Start splash
        initSplash();
    }

    // Run when DOM is ready
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }
})();
