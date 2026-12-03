import { useEffect, useState } from "react";
import "./Admin.css";

const API = import.meta.env.VITE_API_BASE_URL;

/* ---------- Presentational helpers (no logic) ---------- */

function LogoMark() {
  return (
    <svg className="admin-logo" viewBox="0 0 32 32" width="28" height="28" aria-hidden="true">
      <defs>
        <linearGradient id="tf-admin-logo" x1="0" y1="0" x2="32" y2="32" gradientUnits="userSpaceOnUse">
          <stop offset="0" stopColor="#ff3d81" />
          <stop offset="1" stopColor="#ffb02e" />
        </linearGradient>
      </defs>
      <path
        d="M4 9a3 3 0 0 1 3-3h18a3 3 0 0 1 3 3v3.2a3.8 3.8 0 0 0 0 7.6V23a3 3 0 0 1-3 3H7a3 3 0 0 1-3-3v-3.2a3.8 3.8 0 0 0 0-7.6V9z"
        fill="url(#tf-admin-logo)"
      />
      <path d="M17.5 9v14" stroke="#1a0b2e" strokeWidth="1.8" strokeDasharray="2.2 2.4" strokeLinecap="round" />
    </svg>
  );
}

function Badge({ value }) {
  return (
    <span className={`badge badge-${String(value).toLowerCase()}`}>{value}</span>
  );
}

export default function Admin({ onBack }) {
  const [credentials, setCredentials] = useState(null);
  const [username, setUsername] = useState("admin");
  const [password, setPassword] = useState("");
  const [tab, setTab] = useState("dashboard");
  const [data, setData] = useState([]);
  const [dashboard, setDashboard] = useState(null);
  const [eventId, setEventId] = useState("");
  const [seatId, setSeatId] = useState("");
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const [eventForm, setEventForm] = useState({
    name: "",
    venue: "",
    startsAt: "",
    salesOpenAt: "",
    salesCloseAt: "",
    rowName: "A",
    seatCount: 10,
    category: "GENERAL",
  });

  async function api(path, options = {}) {
    const response = await fetch(`${API}${path}`, {
      ...options,
      headers: {
        "Content-Type": "application/json",
        Authorization: `Basic ${credentials}`,
        ...options.headers,
      },
    });

    const text = await response.text();
    const result = text ? JSON.parse(text) : null;

    if (!response.ok) {
      throw new Error(result?.message || `Request failed (${response.status})`);
    }
    return result;
  }

  async function login(e) {
    e.preventDefault();
    setError("");
    setLoading(true);

    const encoded = btoa(`${username}:${password}`);

    try {
      const response = await fetch(`${API}/admin/dashboard`, {
        headers: { Authorization: `Basic ${encoded}` },
      });

      if (!response.ok) throw new Error("Invalid admin credentials");

      setCredentials(encoded);
      setDashboard(await response.json());
      setMessage("Admin access granted.");
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function loadTab(selectedTab = tab) {
    if (!credentials) return;
    setLoading(true);
    setError("");
    setMessage("");

    try {
      let result;

      if (selectedTab === "dashboard") {
        result = await api("/admin/dashboard");
        setDashboard(result);
      } else if (selectedTab === "events") {
        result = await api("/admin/events");
      } else if (selectedTab === "bookings") {
        result = await api("/admin/bookings");
      } else if (selectedTab === "holds") {
        result = await api("/admin/holds");
      } else if (selectedTab === "seats" && eventId) {
        result = await api(`/admin/events/${eventId}/seats`);
      } else if (selectedTab === "waitlist" && seatId) {
        result = await api(`/admin/seats/${seatId}/waitlist`);
      }

      setData(Array.isArray(result) ? result : []);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    if (credentials) loadTab(tab);
  }, [credentials, tab]);

  async function createEvent(e) {
    e.preventDefault();
    setLoading(true);
    setError("");
    setMessage("");

    try {
      const toIso = (value) => value ? new Date(value).toISOString() : null;

      const result = await api("/admin/events", {
        method: "POST",
        body: JSON.stringify({
          name: eventForm.name,
          venue: eventForm.venue,
          startsAt: toIso(eventForm.startsAt),
          salesOpenAt: toIso(eventForm.salesOpenAt),
          salesCloseAt: toIso(eventForm.salesCloseAt),
          rows: [{
            rowName: eventForm.rowName,
            seatCount: Number(eventForm.seatCount),
            category: eventForm.category,
          }],
        }),
      });

      setMessage(`Event created. Event ID: ${result.id}. Seats: ${result.totalSeats}`);
      setTab("events");
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function cancelBooking(id) {
    const reason = window.prompt("Reason for cancelling this booking:");
    if (!reason?.trim()) return;

    try {
      await api(`/admin/bookings/${id}/cancel`, {
        method: "POST",
        body: JSON.stringify({ reason }),
      });
      setMessage("Booking cancelled.");
      loadTab("bookings");
    } catch (err) {
      setError(err.message);
    }
  }

  async function cancelHold(id) {
    if (!window.confirm("Cancel this hold?")) return;

    try {
      await api(`/admin/holds/${id}/cancel`, { method: "POST" });
      setMessage("Hold cancelled or expired.");
      loadTab("holds");
    } catch (err) {
      setError(err.message);
    }
  }

  async function updateSeat(id, active) {
    try {
      await api(`/admin/seats/${id}/status`, {
        method: "PATCH",
        body: JSON.stringify({ active }),
      });
      setMessage("Seat status updated.");
      loadTab("seats");
    } catch (err) {
      setError(err.message);
    }
  }

  async function removeWaitlist(id) {
    if (!window.confirm("Remove this waitlist entry?")) return;

    try {
      await api(`/admin/waitlist/${id}`, { method: "DELETE" });
      setMessage("Waitlist entry removed.");
      loadTab("waitlist");
    } catch (err) {
      setError(err.message);
    }
  }

  function logout() {
    setCredentials(null);
    setPassword("");
    setDashboard(null);
    setData([]);
    setTab("dashboard");
  }

  if (!credentials) {
    return (
      <main className="admin-login">
        <button onClick={onBack} className="admin-back">← Customer portal</button>
        <form className="admin-login-card" onSubmit={login}>
          <div className="admin-login-brand">
            <LogoMark />
            <span>Ticket<b>Flow</b></span>
          </div>
          <p className="admin-eyebrow">Management console</p>
          <h1>Admin sign in</h1>
          <div className="admin-field">
            <label htmlFor="admin-username">Username</label>
            <input id="admin-username" value={username} onChange={e => setUsername(e.target.value)} required />
          </div>
          <div className="admin-field">
            <label htmlFor="admin-password">Password</label>
            <input id="admin-password" type="password" value={password}
              onChange={e => setPassword(e.target.value)} required />
          </div>
          <button disabled={loading}>{loading ? "Signing in..." : "Sign in"}</button>
          {error && <p className="admin-error" role="alert">{error}</p>}
        </form>
      </main>
    );
  }

  return (
    <main className="admin-app">
      <header className="admin-header">
        <div className="admin-title">
          <LogoMark />
          <div>
            <p className="admin-eyebrow">TicketFlow</p>
            <h1>Administration</h1>
          </div>
        </div>
        <div className="admin-header-actions">
          <button onClick={onBack}>Customer portal</button>
          <button className="admin-signout" onClick={logout}>Sign out</button>
        </div>
      </header>

      <nav className="admin-nav">
        {["dashboard", "events", "seats", "bookings", "holds", "waitlist"].map(item => (
          <button key={item} className={tab === item ? "active" : ""}
            onClick={() => setTab(item)}>
            {item}
          </button>
        ))}
      </nav>

      {message && <p className="admin-success" role="status">{message}</p>}
      {error && <p className="admin-error" role="alert">{error}</p>}

      {tab === "dashboard" && (
        <section className="admin-section">
          <h2>Dashboard</h2>
          <div className="admin-stats">
            {Object.entries(dashboard || {}).map(([key, value]) => (
              <article key={key}>
                <span>{key.replace(/([A-Z])/g, " $1")}</span>
                <strong>{value}</strong>
              </article>
            ))}
          </div>
        </section>
      )}

      {tab === "events" && (
        <section className="admin-section">
          <h2>Events</h2>
          <form className="admin-form" onSubmit={createEvent}>
            <h3>Create event</h3>
            <div className="admin-form-grid">
              <div className="admin-field">
                <label>Event name</label>
                <input placeholder="Event name" required value={eventForm.name}
                  onChange={e => setEventForm({...eventForm, name:e.target.value})} />
              </div>
              <div className="admin-field">
                <label>Venue</label>
                <input placeholder="Venue" required value={eventForm.venue}
                  onChange={e => setEventForm({...eventForm, venue:e.target.value})} />
              </div>
              <div className="admin-field">
                <label>Event date and time</label>
                <input type="datetime-local" required value={eventForm.startsAt}
                  onChange={e => setEventForm({...eventForm, startsAt:e.target.value})} />
              </div>
              <div className="admin-field">
                <label>Sales open</label>
                <input type="datetime-local" value={eventForm.salesOpenAt}
                  onChange={e => setEventForm({...eventForm, salesOpenAt:e.target.value})} />
              </div>
              <div className="admin-field">
                <label>Sales close</label>
                <input type="datetime-local" value={eventForm.salesCloseAt}
                  onChange={e => setEventForm({...eventForm, salesCloseAt:e.target.value})} />
              </div>
            </div>
            <div className="admin-form-row">
              <div className="admin-field">
                <label>Row name</label>
                <input placeholder="Row name" required value={eventForm.rowName}
                  onChange={e => setEventForm({...eventForm, rowName:e.target.value})} />
              </div>
              <div className="admin-field">
                <label>Seats in row</label>
                <input type="number" min="1" max="1000" required
                  value={eventForm.seatCount}
                  onChange={e => setEventForm({...eventForm, seatCount:e.target.value})} />
              </div>
              <div className="admin-field">
                <label>Category</label>
                <select value={eventForm.category}
                  onChange={e => setEventForm({...eventForm, category:e.target.value})}>
                  <option>GENERAL</option>
                  <option>VIP</option>
                </select>
              </div>
            </div>
            <button className="admin-primary" disabled={loading}>Create event and seats</button>
          </form>

          <div className="admin-toolbar">
            <button onClick={() => loadTab("events")}>↻ Refresh events</button>
          </div>
          <div className="admin-table-wrap">
            <table>
              <thead><tr><th>ID</th><th>Event</th><th>Venue</th><th>Status</th><th>Seats</th></tr></thead>
              <tbody>{data.map(e => (
                <tr key={e.id}>
                  <td>{e.id}</td><td>{e.name}</td><td>{e.venue}</td>
                  <td><Badge value={e.status} /></td><td>{e.totalSeats}</td>
                </tr>
              ))}</tbody>
            </table>
          </div>
        </section>
      )}

      {tab === "seats" && (
        <section className="admin-section">
          <h2>Seat management</h2>
          <div className="admin-inline">
            <input type="number" placeholder="Event ID" value={eventId}
              onChange={e => setEventId(e.target.value)} />
            <button onClick={() => loadTab("seats")}>Load seats</button>
          </div>
          <div className="admin-table-wrap">
            <table>
              <thead><tr><th>Seat</th><th>Row</th><th>Category</th><th>Status</th><th>Action</th></tr></thead>
              <tbody>{data.map(s => (
                <tr key={s.id}>
                  <td>{s.seatLabel}</td><td>{s.rowLabel}</td><td>{s.category}</td>
                  <td><Badge value={s.status} /></td>
                  <td><button disabled={s.status === "BOOKED" || s.status === "HELD"}
                    onClick={() => updateSeat(s.id, !s.active)}>
                    {s.active ? "Deactivate" : "Activate"}
                  </button></td>
                </tr>
              ))}</tbody>
            </table>
          </div>
        </section>
      )}

      {tab === "bookings" && (
        <section className="admin-section">
          <h2>Bookings</h2>
          <div className="admin-table-wrap">
            <table>
              <thead><tr><th>Booking ID</th><th>Email</th><th>Seat</th><th>Event</th><th>Status</th><th>Action</th></tr></thead>
              <tbody>{data.map(b => (
                <tr key={b.id}>
                  <td>{b.id}</td><td>{b.customerEmail}</td><td>{b.seatLabel}</td>
                  <td>{b.eventName}</td><td><Badge value={b.status} /></td>
                  <td>{b.status === "CONFIRMED" &&
                    <button className="danger" onClick={() => cancelBooking(b.id)}>Cancel</button>}</td>
                </tr>
              ))}</tbody>
            </table>
          </div>
        </section>
      )}

      {tab === "holds" && (
        <section className="admin-section">
          <h2>Seat holds</h2>
          <div className="admin-table-wrap">
            <table>
              <thead><tr><th>Hold ID</th><th>Email</th><th>Seat</th><th>Expires</th><th>Status</th><th>Action</th></tr></thead>
              <tbody>{data.map(h => (
                <tr key={h.id}>
                  <td>{h.id}</td><td>{h.customerEmail}</td><td>{h.seatLabel}</td>
                  <td>{h.expiresAt ? new Date(h.expiresAt).toLocaleString() : "-"}</td>
                  <td><Badge value={h.status} /></td>
                  <td>{h.status === "ACTIVE" &&
                    <button className="danger" onClick={() => cancelHold(h.id)}>Cancel</button>}</td>
                </tr>
              ))}</tbody>
            </table>
          </div>
        </section>
      )}

      {tab === "waitlist" && (
        <section className="admin-section">
          <h2>Waitlist management</h2>
          <div className="admin-inline">
            <input type="number" placeholder="Seat ID" value={seatId}
              onChange={e => setSeatId(e.target.value)} />
            <button onClick={() => loadTab("waitlist")}>Load waitlist</button>
          </div>
          <div className="admin-table-wrap">
            <table>
              <thead><tr><th>Entry</th><th>Email</th><th>Seat</th><th>Status</th><th>Action</th></tr></thead>
              <tbody>{data.map(w => (
                <tr key={w.id}>
                  <td>{w.id}</td><td>{w.customerEmail}</td><td>{w.seatLabel}</td>
                  <td><Badge value={w.status} /></td>
                  <td><button className="danger" onClick={() => removeWaitlist(w.id)}>Remove</button></td>
                </tr>
              ))}</tbody>
            </table>
          </div>
        </section>
      )}

      {loading && <p className="admin-loading">Loading...</p>}
    </main>
  );
}