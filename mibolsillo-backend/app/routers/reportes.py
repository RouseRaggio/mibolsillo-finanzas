"""Resumen de inicio y reportes por periodo."""
from datetime import datetime

from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session

from .. import models, schemas, seguridad
from ..database import get_db
from ..servicios import resumen as svc

router = APIRouter(tags=["reportes"])


@router.get("/resumen", response_model=schemas.ResumenOut)
def resumen(u=Depends(seguridad.usuario_actual), db: Session = Depends(get_db)):
    hoy = datetime.now()
    todo = svc.totales(db, u.id, None, None)
    mes = svc.totales(db, u.id, svc.inicio_mes(hoy), svc.mes_siguiente(hoy))
    recientes = db.query(models.Movimiento).filter_by(usuario_id=u.id) \
        .order_by(models.Movimiento.fecha.desc(), models.Movimiento.id.desc()).limit(5).all()
    pendientes = db.query(models.Detectado).filter_by(usuario_id=u.id, estado="POR_REVISAR").count()
    return {"saldo": todo["ingresos"] - todo["gastos"],
            "total_ingresos": mes["ingresos"], "total_gastos": mes["gastos"],
            "mes": svc.nombre_mes(hoy), "recientes": recientes,
            "detectados_pendientes": pendientes, "alertas": svc.alertas(db, u.id, hoy)}


@router.get("/reportes", response_model=schemas.ReporteOut)
def reportes(periodo: str = "MES", u=Depends(seguridad.usuario_actual), db: Session = Depends(get_db)):
    if periodo not in ("SEMANA", "MES", "ANIO"):
        raise HTTPException(400, "El periodo debe ser SEMANA, MES o ANIO")
    return svc.reporte(db, u.id, periodo)
