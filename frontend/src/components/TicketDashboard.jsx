import React, { useState } from 'react';
import { useIdempotencyKey } from '../hooks/useIdempotencyKey';

export default function TicketDashboard() {
  const [seatId, setSeatId] = useState('VIP-1');
  const [statusMsg, setStatusMsg] = useState('Select a seat to reserve');
  const { idempotencyKey, regenerateKey } = useIdempotencyKey();

  const handleCheckout = async () => {
    setStatusMsg('Acquiring distributed lock...');
    try {
      const response = await fetch('/api/v1/reservations', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Idempotency-Key': idempotencyKey
        },
        body: JSON.stringify({
          eventId: 'CONCERT-2027',
          seatId,
          userId: 'web-user-1'
        })
      });
      const data = await response.json();
      if (response.status === 202) {
        setStatusMsg(`Reserved! Order ID: ${data.orderId}`);
      } else {
        setStatusMsg(`Conflict: ${data.error}`);
      }
    } catch (err) {
      setStatusMsg('Network error communicating with gateway');
    }
  };

  return (
    <div style={{ fontFamily: 'sans-serif', maxWidth: 520, margin: '40px auto' }}>
      <h1>Flash-Sale Ticketing Engine</h1>
      <p>Idempotency Key: <code>{idempotencyKey}</code></p>
      <label htmlFor="seat-input">Seat ID: </label>
      <input
        id="seat-input"
        value={seatId}
        onChange={(e) => {
          setSeatId(e.target.value);
          regenerateKey();
        }}
      />
      <button onClick={handleCheckout} style={{ marginLeft: 8 }}>
        Instant Reserve
      </button>
      <p data-testid="status-banner">{statusMsg}</p>
    </div>
  );
}
