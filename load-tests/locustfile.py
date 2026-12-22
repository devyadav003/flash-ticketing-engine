import uuid
import random
from locust import HttpUser, task, between

class FlashSaleBuyer(HttpUser):
    wait_time = between(0.1, 0.5)

    @task
    def attempt_ticket_purchase(self):
        # 2,000 simulated buyers competing for only 50 seats (VIP-1 to VIP-50)
        seat_id = f"VIP-{random.randint(1, 50)}"
        idem_key = str(uuid.uuid4())
        payload = {
            "eventId": "SUMMER-COOP-2027",
            "seatId": seat_id,
            "userId": f"buyer-{uuid.uuid4().hex[:8]}"
        }
        with self.client.post(
            "/api/v1/reservations",
            json=payload,
            headers={"Idempotency-Key": idem_key},
            catch_response=True
        ) as response:
            if response.status_code in (202, 409):
                response.success()
            else:
                response.failure(f"Unexpected status: {response.status_code}")
