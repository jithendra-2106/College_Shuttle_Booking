
const API = "http://localhost:8080/api";

async function loadSummary() {

    const route = document.getElementById("route").value;
    const time = document.getElementById("time").value;

    document.getElementById("summaryRoute").textContent = route;
    document.getElementById("summaryTime").textContent = time;

    try {

        const response = await fetch(
            `${API}/shuttle?route=${encodeURIComponent(route)}&time=${encodeURIComponent(time)}`
        );

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.error);
        }

        document.getElementById("bookedSeats").textContent =
            data.bookedSeats;

        document.getElementById("remainingSeats").textContent =
            data.remainingSeats;

        document.getElementById("totalSeats").textContent =
            data.totalSeats;

        const list = document.getElementById("passengerList");

        list.innerHTML = "";

        if (data.passengers.length === 0) {

            list.innerHTML = "<li>No bookings yet</li>";

        } else {

            data.passengers.forEach(name => {

                const li = document.createElement("li");
                li.textContent = name;
                list.appendChild(li);

            });
        }

    } catch (error) {

        showMessage("Cannot connect to Java server!", "red");

    }
}


function showMessage(message, color) {

    const element = document.getElementById("message");

    element.textContent = message;
    element.style.color = color;

}


async function sendBooking(endpoint) {

    const route = document.getElementById("route").value;
    const time = document.getElementById("time").value;
    const name = document.getElementById("passenger").value.trim();

    if (name === "") {
        showMessage("Please enter your name!", "red");
        return;
    }

    try {

        const response = await fetch(`${API}/${endpoint}`, {

            method: "POST",

            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },

            body: new URLSearchParams({
                route: route,
                time: time,
                name: name
            })

        });

        const data = await response.json();

        showMessage(
            data.message || data.error,
            response.ok ? "green" : "red"
        );

        if (response.ok) {
            document.getElementById("passenger").value = "";
        }

        await loadSummary();

    } catch (error) {

        showMessage("Cannot connect to Java server!", "red");

    }
}


function bookSeat() {
    sendBooking("book");
}


function cancelBooking() {
    sendBooking("cancel");
}


// Load booking information when route or time changes

document.getElementById("route").addEventListener(
    "change", loadSummary
);

document.getElementById("time").addEventListener(
    "change", loadSummary
);


// Load initial booking information

loadSummary();
