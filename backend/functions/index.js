// Sends push notifications for Exodus Community Connect.
// Messages are data-only; the Android app builds the notification itself.
// Phones receive them according to their topic subscriptions:
//   new_events  -> "New Events" toggle
//   live_alerts -> "Instant Alerts" toggle
const { onDocumentCreated, onDocumentUpdated } = require("firebase-functions/v2/firestore");
const admin = require("firebase-admin");

admin.initializeApp();

// Change this to the time zone your events are held in.
const TIME_ZONE = "Australia/Sydney";

function when(e) {
  return new Intl.DateTimeFormat("en-AU", {
    weekday: "long", day: "numeric", month: "short",
    hour: "numeric", minute: "2-digit", timeZone: TIME_ZONE,
  }).format(new Date(e.startMillis));
}

function send(topic, type, eventId, title, body) {
  return admin.messaging().send({
    topic,
    data: { type, eventId, title, body },
    android: { priority: "high" },
  });
}

exports.onEventCreated = onDocumentCreated("events/{id}", async (event) => {
  const e = event.data.data();
  const id = event.params.id;
  if (e.status === "live") {
    await send("live_alerts", "live", id, `Happening now: ${e.title}`, `${e.location} • ${when(e)}`);
  } else if (e.status === "upcoming") {
    await send("new_events", "new", id, `New event: ${e.title}`, `${when(e)} • ${e.location}`);
  }
});

exports.onEventUpdated = onDocumentUpdated("events/{id}", async (event) => {
  const before = event.data.before.data();
  const after = event.data.after.data();
  if (before.status !== "live" && after.status === "live") {
    await send(
      "live_alerts", "live", event.params.id,
      `Happening now: ${after.title}`, `${after.location} • ${when(after)}`
    );
  }
});
