import sys
import uuid
import requests

BASE_URL = "http://localhost:8080"

def run_smoke_tests():
    # 1. Health & Readiness Probe
    health = requests.get(f"{BASE_URL}/actuator/health", timeout=5)
    assert health.status_code == 200 and health.json()["status"] == "UP", "Backend unhealthy"

    # 2. Idempotent Checkout Flow
    idem_key = str(uuid.uuid4())
    payload = {"eventId": "1", "seatId": "VIP-1", "userId": "smoke-tester"}
    headers = {"Idempotency-Key": idem_key}

    res1 = requests.post(f"{BASE_URL}/api/v1/reservations", json=payload, headers=headers, timeout=5)
    assert res1.status_code == 202, f"Expected 202 Accepted, got {res1.status_code}"

    # 3. Duplicate Request Must Return Cached Response (No Double Charge)
    res2 = requests.post(f"{BASE_URL}/api/v1/reservations", json=payload, headers=headers, timeout=5)
    assert res2.status_code == 202 and res2.json()["orderId"] == res1.json()["orderId"], "Idempotency check failed"

    # 4. Contended Seat With Different User & Idempotency Key Must Return 409 Conflict
    contended_headers = {"Idempotency-Key": str(uuid.uuid4())}
    res3 = requests.post(f"{BASE_URL}/api/v1/reservations", json=payload, headers=contended_headers, timeout=5)
    assert res3.status_code == 409, f"Expected 409 Conflict on locked seat, got {res3.status_code}"

    print("ALL SMOKE TESTS PASSED")

if __name__ == "__main__":
    try:
        run_smoke_tests()
    except Exception as e:
        print(f"SMOKE TEST FAILED: {e}")
        sys.exit(1)
