from fastapi import APIRouter, HTTPException, Query
from typing import List
import interfaces.api.schemas as schemas

from infrastructure.repositories.plato_repository import PlatoRepository
from infrastructure.repositories.usuario_repository import UsuarioRepository
from infrastructure.repositories.recomendacion_repository import RecomendacionRepository
from infrastructure.services.zen_service import ZenService
from application.use_cases.recomendar_platos import RecomendarPlatosUseCase
from application.use_cases.obtener_plato import ObtenerPlatoUseCase
from application.use_cases.registrar_usuario import RegistrarUsuarioUseCase
from application.use_cases.login_usuario import LoginUsuarioUseCase
from application.use_cases.generar_receta import GenerarRecetaUseCase
from application.use_cases.obtener_receta import ObtenerRecetaUseCase

router = APIRouter()

BASE_URL = "http://10.0.2.2:8000"

repo = PlatoRepository()
usuario_repo = UsuarioRepository()
recomendacion_repo = RecomendacionRepository()
zen_service = ZenService()

recomendar_usecase = RecomendarPlatosUseCase(repo, BASE_URL)
obtener_plato_usecase = ObtenerPlatoUseCase(repo, BASE_URL)
registrar_usuario_usecase = RegistrarUsuarioUseCase(usuario_repo)
login_usuario_usecase = LoginUsuarioUseCase(usuario_repo)
generar_receta_usecase = GenerarRecetaUseCase(zen_service, recomendacion_repo)
obtener_receta_usecase = ObtenerRecetaUseCase(recomendacion_repo)


@router.post("/recomendar-platos", response_model=List[schemas.PlatoRecomendado])
def recomendar_platos(request: schemas.RecomendarRequest):

    ingredientes = [i.lower().strip() for i in request.ingredientes]

    if not ingredientes:
        raise HTTPException(status_code=400, detail="Debe proporcionar ingredientes")

    return recomendar_usecase.ejecutar(ingredientes)


@router.get("/plato/{plato_id}", response_model=schemas.Plato)
def obtener_plato(plato_id: str):

    plato = obtener_plato_usecase.ejecutar(plato_id)

    if not plato:
        raise HTTPException(status_code=404, detail="Plato no encontrado")

    return plato


@router.get("/ingredientes", response_model=List[str])
def listar_ingredientes():

    return repo.listar_ingredientes()


@router.get("/platos", response_model=List[schemas.PlatoSimple])
def listar_platos():

    platos = repo.obtener_todos()

    return [
        {
            "id": p.id,
            "nombre": p.nombre,
            "descripcion": p.descripcion,
            "precio": p.precio,
            "ingredientes": p.ingredientes,
            "imagen": f"{BASE_URL}/imagenes/{p.imagen}"
        }
        for p in platos
    ]


# =========================
# USUARIOS
# =========================

@router.post("/usuarios", response_model=schemas.UsuarioResponse, status_code=201)
def registrar_usuario(request: schemas.UsuarioRequest):
    """Registra un nuevo usuario con email, nombre y contraseña."""
    try:
        usuario = registrar_usuario_usecase.ejecutar(
            email=request.email,
            nombre=request.nombre,
            contrasena=request.contrasena
        )
        return usuario
    except ValueError as e:
        raise HTTPException(status_code=400, detail=str(e))


@router.post("/login", response_model=schemas.UsuarioResponse)
def login_usuario(request: schemas.LoginRequest):
    """Inicia sesión con email y contraseña."""
    try:
        usuario = login_usuario_usecase.ejecutar(
            email=request.email,
            contrasena=request.contrasena
        )
        return usuario
    except ValueError as e:
        raise HTTPException(status_code=401, detail=str(e))


# =========================
# RECETAS CON IA
# =========================

@router.post("/recomendar", response_model=schemas.RecetaResponse)
def recomendar_receta(request: schemas.RecomendarRequest):
    """Genera una receta completa con IA a partir de los ingredientes proporcionados."""
    ingredientes = [i.lower().strip() for i in request.ingredientes]

    if not ingredientes:
        raise HTTPException(status_code=400, detail="Debe proporcionar ingredientes")

    try:
        receta = generar_receta_usecase.ejecutar(ingredientes)
        return receta
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Error al generar la receta: {str(e)}")


@router.get("/recetas", response_model=List[schemas.RecetaResponse])
def obtener_receta(ingredientes: List[str] = Query(..., description="Ingredientes a buscar en las recetas")):
    """Obtiene recetas generadas previamente que contengan los ingredientes indicados."""
    ingredientes = [i.lower().strip() for i in ingredientes]

    if not ingredientes:
        raise HTTPException(status_code=400, detail="Debe proporcionar ingredientes")

    recetas = obtener_receta_usecase.ejecutar(ingredientes)

    if not recetas:
        raise HTTPException(status_code=404, detail="No se encontraron recetas con esos ingredientes")

    return recetas
