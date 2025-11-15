document.addEventListener("DOMContentLoaded", () => {

    const form = document.querySelector("#booking-form");
    if (!form) return;

    form.addEventListener("submit", async (e) => {
        e.preventDefault();

        const msg = document.querySelector("#booking-message");
        msg.innerHTML = " Отправка...";
        msg.className = "";

        const formData = new FormData(form);

        try {
            const response = await fetch("/boardgames/bookings/create", {
                method: "POST",
                body: formData
            });

            if (response.redirected) {
                window.location.href = response.url;
                return;
            }

            if (response.ok) {
                msg.className = "success";
                msg.innerHTML = "Вы успешно записались! ✔";
            } else {
                msg.className = "error";
                msg.innerHTML = "Ошибка. Возможно, мест больше нет.";
            }

        } catch (e) {
            msg.className = "error";
            msg.innerHTML = "Произошла ошибка при отправке.";
        }
    });

});
