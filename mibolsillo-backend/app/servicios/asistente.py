"""Bolsi: asistente de finanzas con Google Gemini (function calling)."""
import os
from datetime import datetime

from fastapi import HTTPException
from sqlalchemy.orm import Session

from .. import models
from . import herramientas as h
from .resumen import MESES

DIAS = ["lunes", "martes", "miércoles", "jueves", "viernes", "sábado", "domingo"]
MODELO_DEFECTO = "gemini-3.8-flash"
SUGERENCIAS_BASE = ["¿Cuánto he gastado este mes?", "¿Cómo van mis metas?"]


def _instruccion() -> str:
    hoy = datetime.now()
    fecha = f"{DIAS[hoy.weekday()]} {hoy.day} de {MESES[hoy.month - 1].lower()} de {hoy.year}"
    return (
        "Eres Bolsi, el asistente de la app de finanzas personales MiBolsillo. "
        "Responde siempre en español, de forma corta y amable. "
        "Solo hablas de finanzas personales del usuario; si piden otra cosa, redirige con cortesía. "
        "Todas las cifras (saldos, gastos, metas) deben salir de las herramientas, nunca las inventes. "
        "No das asesoría de inversión y no ejecutas pagos ni transferencias; solo registras "
        "ingresos y gastos en la app. Los montos están en pesos colombianos (COP). "
        f"Hoy es {fecha}. "
        "Al final de cada respuesta agrega una línea nueva con el formato exacto "
        "'SUGERENCIAS: pregunta corta 1 | pregunta corta 2' con dos sugerencias de lo que el usuario podría pedir."
    )


def _separar_sugerencias(texto: str) -> tuple[str, list[str]]:
    lineas = texto.strip().splitlines()
    sugerencias = []
    for i in range(len(lineas) - 1, -1, -1):
        if lineas[i].strip().upper().startswith("SUGERENCIAS:"):
            partes = lineas[i].split(":", 1)[1].split("|")
            sugerencias = [p.strip() for p in partes if p.strip()][:2]
            lineas = lineas[:i]
            break
    cuerpo = "\n".join(lineas).strip()
    for s in SUGERENCIAS_BASE:
        if len(sugerencias) >= 2:
            break
        if s not in sugerencias:
            sugerencias.append(s)
    return cuerpo, sugerencias


def responder(db: Session, usuario_id: int, mensaje: str) -> dict:
    """Envía el mensaje a Gemini; las herramientas se ejecutan aquí, en el backend."""
    clave = os.getenv("GEMINI_API_KEY")
    if not clave:
        raise HTTPException(503, "El asistente no está configurado: falta GEMINI_API_KEY en el servidor")

    from google import genai
    from google.genai import errors, types

    creado = {"movimiento_id": None}

    # Funciones que ve Gemini: su docstring y sus tipos describen la herramienta
    def consultar_resumen(periodo: str = "MES") -> dict:
        """Ingresos, gastos y saldo del usuario. periodo: SEMANA (semana actual), MES (mes actual) o ANIO (año actual)."""
        return h.consultar_resumen(db, usuario_id, periodo)

    def gastos_por_categoria(periodo: str = "MES", categoria: str = "") -> dict:
        """Gastos del usuario agrupados por categoría en un periodo (SEMANA, MES o ANIO). Si se da categoria, solo esa."""
        return h.gastos_por_categoria(db, usuario_id, periodo, categoria)

    def registrar_movimiento(tipo: str, monto: int, descripcion: str, categoria: str) -> dict:
        """Registra un movimiento de hoy. tipo: INGRESO o GASTO. monto: entero en pesos COP. categoria: nombre de una categoría existente."""
        r = h.registrar_movimiento(db, usuario_id, tipo, monto, descripcion, categoria)
        if r.get("ok"):
            creado["movimiento_id"] = r["movimiento_id"]
        return r

    def crear_meta(categoria: str, limite: int) -> dict:
        """Crea (o actualiza) la meta de gasto mensual de una categoría de gasto. limite: entero en pesos COP."""
        return h.crear_meta(db, usuario_id, categoria, limite)

    def consultar_metas() -> dict:
        """Lista las metas del usuario con lo gastado este mes y el porcentaje."""
        return h.consultar_metas(db, usuario_id)

    # Últimos 10 mensajes como contexto
    previos = db.query(models.MensajeChat).filter_by(usuario_id=usuario_id) \
        .order_by(models.MensajeChat.id.desc()).limit(10).all()[::-1]
    while previos and previos[0].rol != "usuario":
        previos.pop(0)
    contenido = [types.Content(role="user" if m.rol == "usuario" else "model",
                               parts=[types.Part(text=m.texto)]) for m in previos]
    contenido.append(types.Content(role="user", parts=[types.Part(text=mensaje)]))

    config = types.GenerateContentConfig(
        system_instruction=_instruccion(),
        tools=[consultar_resumen, gastos_por_categoria, registrar_movimiento, crear_meta, consultar_metas],
        automatic_function_calling=types.AutomaticFunctionCallingConfig(maximum_remote_calls=5),
    )
    try:
        cliente = genai.Client(api_key=clave)
        r = cliente.models.generate_content(
            model=os.getenv("GEMINI_MODEL", MODELO_DEFECTO), contents=contenido, config=config)
        texto = (r.text or "").strip()
    except errors.APIError as e:
        if e.code == 429:
            raise HTTPException(503, "El asistente alcanzó su límite de uso gratuito. Intenta de nuevo en unos minutos")
        raise HTTPException(503, "El asistente no está disponible en este momento. Intenta más tarde")
    except Exception:
        raise HTTPException(503, "No se pudo conectar con el asistente. Intenta más tarde")
    if not texto:
        texto = "No pude generar una respuesta. ¿Puedes repetir la pregunta?"

    cuerpo, sugerencias = _separar_sugerencias(texto)
    return {"respuesta": cuerpo or texto, "movimiento_id": creado["movimiento_id"],
            "sugerencias": sugerencias}
