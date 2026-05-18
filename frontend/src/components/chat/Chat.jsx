import { useState, useEffect, useRef, useCallback } from "react";
import { Client } from "@stomp/stompjs";
import { useCookies } from "react-cookie";
import "./chat.scss";

const BACKEND = import.meta.env.VITE_API_URL ?? "http://localhost:9090";

// Stable topic name regardless of who sends first
function buildTopic(rideId, userA, userB) {
  const [a, b] = [userA, userB].sort();
  return `/topic/chat/${rideId}/${a}-${b}`;
}

function Chat({ rideId, otherUsername, otherUserImage }) {
  const [cookies] = useCookies(["username", "image", "role", "token"]);
  const [messages, setMessages] = useState([]);
  const [input, setInput] = useState("");
  const [open, setOpen] = useState(true);
  const [connected, setConnected] = useState(false);
  const stompClient = useRef(null);
  const bottomRef = useRef(null);

  const me = cookies.username;
  const token = cookies.token; // JWT from cookie

  // ── Load history ────────────────────────────────────────────
  useEffect(() => {
    if (!rideId || !otherUsername) return;

    fetch(
      `${BACKEND}/api/chat/history?rideId=${rideId}&other=${otherUsername}`,
      {
        headers: { Authorization: `Bearer ${token}` },
        credentials: "include",
      }
    )
      .then((r) => r.json())
      .then(setMessages)
      .catch(console.error);
  }, [rideId, otherUsername, token]);

  // ── WebSocket connection ────────────────────────────────────
  useEffect(() => {
    if (!rideId || !otherUsername || !me) return;

    const topic = buildTopic(rideId, me, otherUsername);

   const client = new Client({
  brokerURL: `ws://localhost:9090/ws?token=${token}`,
  reconnectDelay: 5000,
  onConnect: () => {
    setConnected(true);
    client.subscribe(topic, (frame) => {
      const msg = JSON.parse(frame.body);
      setMessages((prev) =>
        prev.some((m) => m.id === msg.id) ? prev : [...prev, msg]
      );
    });
  },
  onDisconnect: () => setConnected(false),
  onStompError: (frame) => console.error("STOMP error", frame),
});

    client.activate();
    stompClient.current = client;

    return () => {
      client.deactivate();
      setConnected(false);
    };
  }, [rideId, otherUsername, me, token]);

  // ── Auto-scroll ─────────────────────────────────────────────
  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages]);

  // ── Send ────────────────────────────────────────────────────
  const handleSend = useCallback(() => {
    if (!input.trim() || !stompClient.current?.connected) return;

    stompClient.current.publish({
      destination: `/app/chat/${rideId}`,
      body: JSON.stringify({
        receiverUsername: otherUsername,
        content: input.trim(),
      }),
    });

    setInput("");
  }, [input, rideId, otherUsername]);

  const handleKeyDown = (e) => {
    if (e.key === "Enter" && !e.shiftKey) {
      e.preventDefault();
      handleSend();
    }
  };
useEffect(() => {
  console.log("All cookies:", cookies);
}, []);
  const isOwn = (msg) => msg.senderUsername === me;

  // ── Render ──────────────────────────────────────────────────
  return (
    <div className="chat">
      <div className="messages">
        <h1>{cookies.role === "RIDER" ? "Rider Chat" : "Passenger Chat"}</h1>
        {messages.map((msg, i) => (
          <div key={msg.id ?? i} className={`message ${isOwn(msg) ? "own" : ""}`}>
            <img
              src={isOwn(msg) ? cookies.image : otherUserImage}
              alt="avatar"
            />
            <span>{isOwn(msg) ? me : otherUsername}</span>
            <p>{msg.content}</p>
          </div>
        ))}
      </div>

      {open && (
        <div className="chatBox">
          <div className="top">
            <div className="user">
              <img src={otherUserImage} alt={otherUsername} />
              <span>{otherUsername}</span>
              {/* Live connection indicator */}
              <span
                style={{
                  width: 8, height: 8, borderRadius: "50%",
                  background: connected ? "#22c55e" : "#ef4444",
                  display: "inline-block", marginLeft: 6,
                }}
              />
            </div>
            <span className="close" onClick={() => setOpen(false)}>✕</span>
          </div>

          <div className="center">
            {messages.map((msg, i) => (
              <div key={msg.id ?? i} className={`chatMessage ${isOwn(msg) ? "own" : ""}`}>
                <p>{msg.content}</p>
                <span>
                  {msg.sentAt
                    ? new Date(msg.sentAt).toLocaleTimeString([], {
                        hour: "2-digit",
                        minute: "2-digit",
                      })
                    : "Just now"}
                </span>
              </div>
            ))}
            <div ref={bottomRef} />
          </div>

            
          <div className="bottom">
            <textarea
              placeholder={connected ? "Type a message..." : "Connecting..."}
              value={input}
              disabled={!connected}
              onChange={(e) => setInput(e.target.value)}
              onKeyDown={handleKeyDown}
            />
            <button onClick={handleSend} disabled={!connected || !input.trim()}>
              Send
            </button>
          </div>
        </div>
      )}
    </div>
  );
}

export default Chat;