import os
import logging
import requests
import pandas as pd
from dotenv import load_dotenv

load_dotenv(dotenv_path=os.path.join(os.path.dirname(__file__), "..", "..", "..", ".env"))

logger = logging.getLogger(__name__)


class PersonaClient:
    def __init__(self):
        self.base_url = os.getenv("SPRINGBOOT_URL", "http://localhost:8080")

    def get_personas_dataframe(self) -> pd.DataFrame:
        try:
            resp = requests.get(f"{self.base_url}/api/personas", timeout=5)
            resp.raise_for_status()
            data = resp.json()
            if not data:
                return pd.DataFrame()
            df = pd.DataFrame(data)
            return df
        except requests.RequestException as e:
            logger.warning(f"No se pudo obtener personas desde Spring Boot: {e}")
            return pd.DataFrame()
