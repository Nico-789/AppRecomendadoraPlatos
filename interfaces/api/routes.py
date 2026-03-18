from fastapi import APIRouter, HTTPException
from typing import List
import interfaces.api.schemas as schemas

from infrastructure.repositories.plato_repository import PlatoRepository
from application.use_cases.recomendar_platos import RecomendarPlatosUseCase
from application.use_cases.obtener_plato import ObtenerPlatoUseCase

router = APIRouter()

BASE_URL = "http://10.0.2.2:8000"

repo = PlatoRepository()

recomendar_usecase = RecomendarPlatosUseCase(repo, BASE_URL)
obtener_plato_usecase = ObtenerPlatoUseCase(repo, BASE_URL)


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