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

    # =========================
    # IMAGENES
    # =========================
    IMAGES_PATH: str = "imagenes"
    IMAGES_ROUTE: str = "/imagenes"

    # =========================
    # CORS
    # =========================
    CORS_ORIGINS: list[str] = ["*"]

    class Config:
        env_file = ".env"


settings = Settings()