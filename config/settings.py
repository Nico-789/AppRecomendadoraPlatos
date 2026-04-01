from pydantic import ConfigDict
from pydantic_settings import BaseSettings


class Settings(BaseSettings):

    # =========================
    # API CONFIG
    # =========================
    APP_NAME: str = "API Recomendador de Platos"
    API_VERSION: str = "1.0.0"

    HOST: str = "0.0.0.0"
    PORT: int = 8000

    # =========================
    # BASE URL
    # =========================
    BASE_URL: str = "http://localhost:8000"

    # =========================
    # DATABASE CONFIG
    # =========================
    MONGO_URI: str = "mongodb://localhost:27017"
    DATABASE_NAME: str = "app_platos"

    # =========================
    # COLECCIONES
    # =========================
    PLATOS_COLLECTION: str = "platos"
    INGREDIENTES_COLLECTION: str = "ingredientes"
    USUARIOS_COLLECTION: str = "usuarios"
    RECETAS_COLLECTION: str = "recetas"

    # =========================
    # ZEN OPEN CODE (IA)
    # =========================
    ZEN_API_KEY: str = "sk-6spKsVYE8eBMBv9ZhxKgBAYPvBWOszo4oPr1EU4InRWLK9wBbelipy7Ast1xKS8G"
    ZEN_BASE_URL: str = "https://opencode.ai/zen/v1"
    ZEN_MODEL: str = "big-pickle"

    # =========================
    # IMAGENES
    # =========================
    IMAGES_PATH: str = "imagenes"
    IMAGES_ROUTE: str = "/imagenes"

    # =========================
    # CORS
    # =========================
    CORS_ORIGINS: list[str] = ["*"]

    model_config = ConfigDict(env_file=".env")


settings = Settings()