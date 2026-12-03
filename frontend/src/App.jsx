import { useEffect, useState } from "react";
import "./App.css";
import Admin from "./Admin";
const API = import.meta.env.VITE_API_BASE_URL;

async function api(path, options = {}) {
  const response = await fetch(`${API}${path}`, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...options.headers,
    },
  });

  const text = await response.text();
  const data = text ? JSON.parse(text) : null;

  if (!response.ok) {
    throw new Error(data?.message || `Request failed (${response.status})`);
  }

  return data;
}

/* ---------- Presentational helpers (no logic) ---------- */

function LogoMark() {
  return (
    <svg className="brand-mark" viewBox="0 0 32 32" width="30" height="30" aria-hidden="true">
      <defs>
        <linearGradient id="tf-logo" x1="0" y1="0" x2="32" y2="32" gradientUnits="userSpaceOnUse">
          <stop offset="0" stopColor="#ff3d81" />
          <stop offset="1" stopColor="#ffb02e" />
        </linearGradient>
      </defs>
      <path
        d="M4 9a3 3 0 0 1 3-3h18a3 3 0 0 1 3 3v3.2a3.8 3.8 0 0 0 0 7.6V23a3 3 0 0 1-3 3H7a3 3 0 0 1-3-3v-3.2a3.8 3.8 0 0 0 0-7.6V9z"
        fill="url(#tf-logo)"
      />
      <path
        d="M17.5 9v14"
        stroke="#1a0b2e"
        strokeWidth="1.8"
        strokeDasharray="2.2 2.4"
        strokeLinecap="round"
      />
    </svg>
  );
}

function TicketIcon() {
  return (
    <svg className="ticket-svg" viewBox="0 0 48 48" width="48" height="48" aria-hidden="true">
      <path
        d="M6 14a4 4 0 0 1 4-4h28a4 4 0 0 1 4 4v5a5 5 0 0 0 0 10v5a4 4 0 0 1-4 4H10a4 4 0 0 1-4-4v-5a5 5 0 0 0 0-10v-5z"
        fill="none"
        stroke="currentColor"
        strokeWidth="2.2"
        strokeLinejoin="round"
      />
      <path
        d="M28 12v24"
        stroke="currentColor"
        strokeWidth="2.2"
        strokeDasharray="3 4"
        strokeLinecap="round"
      />
    </svg>
  );
}

function App() {
  const [seats, setSeats] = useState([]);
  const [selectedSeat, setSelectedSeat] = useState(null);
  const [email, setEmail] = useState("");
  const [hold, setHold] = useState(null);
  const [booking, setBooking] = useState(null);
  const [waitlist, setWaitlist] = useState([]);
  const [secondsLeft, setSecondsLeft] = useState(0);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [view, setView] = useState("customer");
  const [waitlistLoaded, setWaitlistLoaded] = useState(false);

  const eventId = 7;

  async function loadSeats() {
    try {
      const data = await api(`/events/${eventId}/seats`);
      setSeats(data);
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => {
    loadSeats();
    const interval = setInterval(loadSeats, 10000);
    return () => clearInterval(interval);
  }, []);

  useEffect(() => {
    if (!hold?.expiresAt) return;

    function updateCountdown() {
      const remaining = Math.max(
        0,
        Math.floor((new Date(hold.expiresAt).getTime() - Date.now()) / 1000)
      );
      setSecondsLeft(remaining);
    }

    updateCountdown();
    const interval = setInterval(updateCountdown, 1000);
    return () => clearInterval(interval);
  }, [hold]);

  function clearMessages() {
    setMessage("");
    setError("");
  }

  async function createHold() {
    clearMessages();

    if (!selectedSeat) {
      setError("Please select an available seat.");
      return;
    }

    if (!email.trim()) {
      setError("Enter your email address first.");
      return;
    }

    setLoading(true);

    try {
      const result = await api(`/seats/${selectedSeat.seatId}/holds`, {
        method: "POST",
        headers: {
          "Idempotency-Key": crypto.randomUUID(),
        },
        body: JSON.stringify({ customerEmail: email.trim() }),
      });

      setHold(result);
      setBooking(null);
      setMessage("Seat held successfully. Complete your booking before the timer expires.");
      await loadSeats();
    } catch (err) {
      setError(err.message);
      await loadSeats();
    } finally {
      setLoading(false);
    }
  }

  async function confirmBooking() {
    if (!hold) return;

    clearMessages();
    setLoading(true);

    try {
      const result = await api(
        `/holds/${hold.holdId}/confirm?customerEmail=${encodeURIComponent(email.trim())}`,
        { method: "POST" }
      );

      setBooking(result);
      setHold(null);
      setSelectedSeat(null);
      setMessage("Booking confirmed successfully!");
      await loadSeats();
    } catch (err) {
      setError(err.message);
      await loadSeats();
    } finally {
      setLoading(false);
    }
  }

  async function cancelHold() {
    if (!hold) return;

    clearMessages();
    setLoading(true);

    try {
      await api(
        `/holds/${hold.holdId}/cancel?customerEmail=${encodeURIComponent(email.trim())}`,
        { method: "POST" }
      );

      setHold(null);
      setMessage("Seat hold cancelled.");
      await loadSeats();
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function cancelBooking() {
    if (!booking) return;

    clearMessages();
    setLoading(true);

    try {
      await api(
        `/bookings/${booking.bookingId}/cancel?customerEmail=${encodeURIComponent(email.trim())}`,
        { method: "POST" }
      );

      setBooking(null);
      setMessage("Booking cancelled successfully.");
      await loadSeats();
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function joinWaitlist() {
    if (!selectedSeat || !email.trim()) {
      setError("Select a seat and enter your email to join the waitlist.");
      return;
    }

    clearMessages();
    setLoading(true);

    try {
      await api(`/seats/${selectedSeat.seatId}/waitlist`, {
        method: "POST",
        body: JSON.stringify({ customerEmail: email.trim() }),
      });

      setMessage("You have joined the waitlist.");
      await loadWaitlist(selectedSeat.seatId);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function loadWaitlist(seatId) {
    clearMessages();
    setWaitlistLoaded(false);

    try {
      const data = await api(`/seats/${seatId}/waitlist`);
      setWaitlist(data);
      setWaitlistLoaded(true);
    } catch (err) {
      setError(err.message);
      setWaitlist([]);
    }
  }

  function chooseSeat(seat) {
    clearMessages();

    if (hold || booking) {
      setError("Finish or cancel your current reservation first.");
      return;
    }

    setSelectedSeat(seat);
    setWaitlist([]);
    setWaitlistLoaded(false);
  }

  const minutes = String(Math.floor(secondsLeft / 60)).padStart(2, "0");
  const seconds = String(secondsLeft % 60).padStart(2, "0");
  if (view === "admin") {
    return <Admin onBack={() => setView("customer")} />;
  }
  return (
    <main className="app">
      <header className="topbar">
        <div className="brand">
          <LogoMark />
          <span className="brand-text">
            Ticket<span>Flow</span>
          </span>
        </div>
        <div className="live">
          <span /> Live seat availability
        </div>
        <button
          className="refresh-btn admin-link"
          onClick={() => setView("admin")}
        >
          Admin Portal
        </button>
      </header>

      <section className="hero">
        <div className="hero-copy">
          <p className="eyebrow">One night. One stage.</p>
          <h1>Spring Music <span>Festival</span></h1>
          <p className="subtitle">
            Experience an unforgettable night of live music.
          </p>
        </div>

        <div className="event-details">
          <div><small>Date</small><strong>15 Jan 2027</strong></div>
          <div><small>Venue</small><strong>Chennai Convention Centre</strong></div>
          <div><small>Location</small><strong>Chennai, India</strong></div>
        </div>
      </section>

      <section className="content">
        <div className="section-heading">
          <div>
            <p className="eyebrow">Choose your spot</p>
            <h2>Select your seat</h2>
          </div>
          <button className="refresh-btn" onClick={loadSeats}>↻ Refresh</button>
        </div>

        <div className="legend">
          <span><i className="available" /> Available</span>
          <span><i className="selected" /> Selected</span>
          <span><i className="held" /> Held</span>
          <span><i className="booked" /> Booked</span>
        </div>

        <div className="seat-layout">
          <div className="stage"><span>Stage</span></div>

          {["A", "B"].map((row) => (
            <div className="seat-row" key={row}>
              <span className="row-label">{row}</span>
              <div className="seat-row-seats">
                {seats
                  .filter((seat) => seat.rowLabel === row)
                  .map((seat) => {
                    const isSelected = selectedSeat?.seatId === seat.seatId;
                    const status = isSelected ? "selected" : seat.status.toLowerCase();

                    return (
                      <button
                        key={seat.seatId}
                        className={`seat ${status}`}
                        disabled={Boolean(hold || booking)}
                        onClick={() => chooseSeat(seat)}
                        title={`${seat.seatLabel} - ${seat.status}`}
                        aria-label={`Seat ${seat.seatLabel}, ${seat.status.toLowerCase()}`}
                        aria-pressed={isSelected}
                      >
                        {seat.seatNumber}
                      </button>
                    );
                  })}
              </div>
            </div>
          ))}
        </div>

        <div className="reservation-grid">
          <section className="panel">
            <p className="eyebrow">Your reservation</p>
            <h2>Book your seat</h2>

            <div className="field">
              <label htmlFor="email">Email address</label>
              <input
                id="email"
                type="email"
                placeholder="you@example.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
              />
            </div>

            {selectedSeat && (
              <div className="selected-info">
                <span>Selected seat</span>
                <strong>{selectedSeat.seatLabel}</strong>
              </div>
            )}

            <button
              className="primary-btn"
              onClick={createHold}
              disabled={
                loading ||
                !selectedSeat ||
                selectedSeat.status !== "AVAILABLE" ||
                Boolean(hold || booking)
              }
            >
              {loading ? "Please wait..." : "Hold this seat"}
            </button>

            <p className="hint">Your seat will be held for 5 minutes.</p>
          </section>

          <section className="panel status-panel">
            <p className="eyebrow">Reservation status</p>
            <h2>Your ticket</h2>

            {hold && (
              <>
                <div className="status-tag">Seat on hold</div>
                <div className="countdown">{minutes}:{seconds}</div>
                <p className="hint">Time remaining to confirm your booking</p>
                <p className="id-line">Hold ID: <code>{hold.holdId}</code></p>
                {secondsLeft > 0 ? (
                  <button className="primary-btn" onClick={confirmBooking} disabled={loading}>
                    Confirm booking
                  </button>
                ) : (
                  <p className="hint">Your hold has expired. Refresh seat availability.</p>
                )}
                <button className="secondary-btn" onClick={cancelHold} disabled={loading}>
                  Cancel hold
                </button>
              </>
            )}

            {booking && (
              <>
                <div className="status-tag success">Booking confirmed</div>
                <p className="id-line">Booking ID:</p>
                <code>{booking.bookingId}</code>
                <button className="secondary-btn danger" onClick={cancelBooking} disabled={loading}>
                  Cancel booking
                </button>
              </>
            )}

            {!hold && !booking && (
              <div className="empty-state">
                <div className="ticket-icon"><TicketIcon /></div>
                <p>Your reservation details will appear here.</p>
              </div>
            )}
          </section>
        </div>

        <section className="panel waitlist-panel">
          <div>
            <p className="eyebrow">Don't miss out</p>
            <h2>Join the waitlist</h2>
            <p className="hint">
              Select a held or booked seat to view or join its waitlist.
            </p>
          </div>

          <div className="waitlist-actions">
            <button
              className="secondary-btn"
              onClick={joinWaitlist}
              disabled={
                loading ||
                !selectedSeat ||
                selectedSeat.status === "AVAILABLE" ||
                Boolean(hold || booking)
              }
            >
              Join waitlist
            </button>
            <button
              className="secondary-btn"
              onClick={() => selectedSeat && loadWaitlist(selectedSeat.seatId)}
              disabled={!selectedSeat || loading}
            >
              View waitlist
            </button>
          </div>

          {waitlistLoaded && (
            <div className="waitlist-list">
              {waitlist.length === 0 ? (
                <p className="hint">
                  No one is currently on this seat's waitlist.
                </p>
              ) : (
                waitlist.map((entry) => (
                  <div key={entry.waitlistEntryId} className="waitlist-entry">
                    <span>{entry.customerEmail}</span>
                    <strong>{entry.status}</strong>

                    {entry.customerEmail.toLowerCase() === email.trim().toLowerCase() &&
                      entry.status === "WAITING" && (
                        <button
                          className="secondary-btn"
                          onClick={async () => {
                            clearMessages();

                            try {
                              await api(
                                `/seats/${selectedSeat.seatId}/waitlist/${entry.waitlistEntryId}?customerEmail=${encodeURIComponent(email.trim())}`,
                                { method: "DELETE" }
                              );

                              setMessage("You left the waitlist.");
                              await loadWaitlist(selectedSeat.seatId);
                            } catch (err) {
                              setError(err.message);
                            }
                          }}
                        >
                          Leave
                        </button>
                      )}
                  </div>
                ))
              )}
            </div>
          )}
        </section>

        {message && <div className="notice success-notice" role="status">{message}</div>}
        {error && <div className="notice error-notice" role="alert">{error}</div>}
      </section>

      <footer>Built with Spring Boot · PostgreSQL · React</footer>
    </main>
  );
}

export default App;