import { useState, useCallback } from 'react';

export function useIdempotencyKey() {
  const [key, setKey] = useState(() => crypto.randomUUID());
  const regenerateKey = useCallback(() => {
    setKey(crypto.randomUUID());
  }, []);
  return { idempotencyKey: key, regenerateKey };
}
