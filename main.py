from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from fastapi.staticfiles import StaticFiles

from config.settings import settings
from interfaces.api.routes import router


# Crear aplicación
app = FastAPI(
    title=settings.APP_NAME,
    version=settings.API_VERSION
)


# =========================
# CORS
# =========================
app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.CORS_ORIGINS,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


# =========================
# Carpeta de imágenes
# =========================
app.mount(
    settings.IMAGES_ROUTE,
    StaticFiles(directory=settings.IMAGES_PATH),
    name="imagenes"
)


# =========================
# Rutas de la API
# =========================
app.include_router(router)


# =========================
# Ruta de prueba
# =========================
@app.get("/")
def root():
    return {
        "mensaje": "API Recomendador de Platos funcionando",
        "version": settings.API_VERSION
    }