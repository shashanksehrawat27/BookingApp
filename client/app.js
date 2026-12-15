const apiBaseInput = document.querySelector("#apiBase");
const formData = (form) => Object.fromEntries(new FormData(form).entries());
const params = (values) => new URLSearchParams(values).toString();

async function request(path, options = {}) {
  const base = apiBaseInput.value.trim().replace(/\/$/, "");
  const response = await fetch(`${base}${path}`, options);
  const body = await response.text();
  if (!response.ok) throw new Error(body || `Request failed (${response.status})`);
  return body;
}

function notice(id, message, isError = false) {
  const element = document.querySelector(`#${id}`);
  element.textContent = message;
  element.className = `notice visible${isError ? " error" : ""}`;
}

function handle(formId, noticeId, action) {
  document.querySelector(`#${formId}`).addEventListener("submit", async (event) => {
    event.preventDefault();
    try {
      notice(noticeId, await action(formData(event.currentTarget)));
    } catch (error) {
      notice(noticeId, error.message, true);
    }
  });
}

handle("showForm", "showNotice", async ({ showId, genre }) =>
  request(`/api/shows/register?${params({ showId, genre })}`, { method: "POST" }));

handle("slotForm", "slotNotice", async ({ showId, capacity, startTime, endTime }) => {
  const slots = [{ showId, capacity: Number(capacity), startTime: `${startTime}:00`, endTime: `${endTime}:00` }];
  return request("/api/shows/onboardSlots", { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(slots) });
});

document.querySelector("#browseForm").addEventListener("submit", async (event) => {
  event.preventDefault();
  const result = document.querySelector("#showsResult");
  try {
    const { genre } = formData(event.currentTarget);
    const shows = JSON.parse(await request(`/api/shows/byGenre/${encodeURIComponent(genre)}`));
    result.className = "result-list";
    result.innerHTML = shows.length
      ? shows.map((show) => `<article class="result-row"><strong>${escapeHtml(show.showId)}</strong><span>${escapeHtml(show.genre)}</span><small>${Object.keys(show.availableSlots || {}).length} slot(s)</small></article>`).join("")
      : '<p class="empty-state">No shows in this genre yet.</p>';
  } catch (error) {
    result.className = "result-list empty-state error-text";
    result.textContent = error.message;
  }
});

handle("bookingForm", "bookingNotice", async ({ userName, showId, time, tickets }) => {
  const message = await request(`/api/bookings/book?${params({ userName, showId, time: `${time}:00`, tickets })}`, { method: "POST" });
  const match = message.match(/Booking id:\s*(\S+)/i);
  if (match) document.querySelector('#cancelForm [name="bookingId"]').value = match[1];
  return message;
});

document.querySelector("#lookupForm").addEventListener("submit", async (event) => {
  event.preventDefault();
  const result = document.querySelector("#bookingsResult");
  try {
    const { userName } = formData(event.currentTarget);
    const bookings = JSON.parse(await request(`/api/bookings/user/${encodeURIComponent(userName)}`));
    result.className = "result-list";
    result.innerHTML = bookings.length
      ? bookings.map((booking) => `<article class="result-row booking-row"><strong>${escapeHtml(booking.bookingId)}</strong><span>${escapeHtml(booking.show.showId)} · ${booking.timeSlot.startTime}</span><small>${booking.ticketsBooked} ticket(s)</small><button class="text-button" data-cancel="${escapeHtml(booking.bookingId)}">Cancel</button></article>`).join("")
      : '<p class="empty-state">No bookings found for this user.</p>';
  } catch (error) {
    result.className = "result-list empty-state error-text";
    result.textContent = error.message;
  }
});

document.querySelector("#bookingsResult").addEventListener("click", (event) => {
  const button = event.target.closest("[data-cancel]");
  if (!button) return;
  document.querySelector('#cancelForm [name="bookingId"]').value = button.dataset.cancel;
  document.querySelector("#cancelForm").requestSubmit();
});

handle("cancelForm", "cancelNotice", async ({ bookingId }) =>
  request(`/api/bookings/cancel?${params({ bookingId })}`, { method: "POST" }));

function escapeHtml(value) {
  return String(value).replace(/[&<>"']/g, (char) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[char]));
}
