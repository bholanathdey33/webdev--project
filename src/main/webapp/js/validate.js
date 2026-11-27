(function () {
    const form = document.getElementById("bookingForm");
    if (!form) return;

    const checkIn = document.getElementById("checkIn");
    const checkOut = document.getElementById("checkOut");
    const error = document.getElementById("formError");
    const today = new Date();
    const browserToday = new Date(today.getTime() - today.getTimezoneOffset() * 60000)
        .toISOString().split("T")[0];
    const minimumCheckIn = checkIn.min || browserToday;
    checkIn.min = minimumCheckIn;

    function nextDate(dateValue) {
        const date = new Date(dateValue + "T00:00:00");
        date.setDate(date.getDate() + 1);
        return [
            date.getFullYear(),
            String(date.getMonth() + 1).padStart(2, "0"),
            String(date.getDate()).padStart(2, "0")
        ].join("-");
    }

    function updateCheckOutMinimum() {
        const earliestCheckIn = checkIn.value > minimumCheckIn
            ? checkIn.value
            : minimumCheckIn;
        checkOut.min = nextDate(earliestCheckIn);
        if (checkOut.value && checkOut.value < checkOut.min) {
            checkOut.value = "";
        }
    }

    checkIn.addEventListener("change", function () {
        updateCheckOutMinimum();
    });
    updateCheckOutMinimum();

    form.addEventListener("submit", function (event) {
        error.hidden = true;
        const data = new FormData(form);
        const name = String(data.get("customerName") || "").trim();
        const email = String(data.get("email") || "").trim();
        const phone = String(data.get("phone") || "").trim();
        const guests = Number(data.get("guests"));
        const rooms = Number(data.get("numberOfRooms"));
        const roomType = String(data.get("roomType") || "");

        let message = "";
        if (!name) message = "Customer name is required.";
        else if (!/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(email)) message = "Please enter a valid email address.";
        else if (!/^\d{10}$/.test(phone)) message = "Phone number must contain exactly 10 digits.";
        else if (!roomType) message = "Please select a room type.";
        else if (!checkIn.value || checkIn.value < minimumCheckIn) message = "Check-in date cannot be in the past.";
        else if (!checkOut.value || checkOut.value <= checkIn.value) message = "Check-out date must be later than check-in date.";
        else if (guests < 1) message = "Number of guests must be at least 1.";
        else if (rooms < 1) message = "Number of rooms must be at least 1.";

        if (message) {
            event.preventDefault();
            error.textContent = message;
            error.hidden = false;
        }
    });
})();
