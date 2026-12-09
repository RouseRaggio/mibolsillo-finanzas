"""Crea (o recrea) el usuario de prueba con datos de septiembre a diciembre de 2026.
Uso:  python seed.py      (usuario roux@correo.com / MiBolsillo2026)"""
from datetime import datetime

from app import models, seguridad
from app.database import Base, SessionLocal, crear_base_si_no_existe, engine
from app.servicios.inicial import crear_datos_iniciales

CORREO, CLAVE = "roux@correo.com", "MiBolsillo2026"

# (mes, día, hora, tipo, monto, descripción, categoría)
M = []


def mov(mes, dia, hora, tipo, monto, desc, cat):
    M.append((mes, dia, hora, tipo, monto, desc, cat))


# Meses completos: septiembre, octubre, noviembre
for mes, extra in ((9, 0), (10, 1), (11, 2)):
    mov(mes, 1, 8, "INGRESO", 2_000_000, "Salario mensual", "Salario")
    mov(mes, 2, 13, "GASTO", 18_500 + extra * 1000, "Almuerzo corrido", "Alimentación")
    mov(mes, 3, 18, "GASTO", 92_000 + extra * 6000, "Mercado de la semana", "Alimentación")
    mov(mes, 5, 7, "GASTO", 24_000, "Bus ida y vuelta", "Transporte")
    mov(mes, 7, 20, "GASTO", 138_000 - extra * 4000, "Factura de energía", "Servicios públicos")
    mov(mes, 9, 12, "GASTO", 21_000, "Almuerzo en la universidad", "Alimentación")
    mov(mes, 10, 19, "GASTO", 32_000, "Cine con amigos", "Entretenimiento")
    mov(mes, 12, 9, "GASTO", 65_000, "Recarga tarjeta de transporte", "Transporte")
    mov(mes, 14, 15, "GASTO", 89_900, "Plan de internet", "Servicios públicos")
    mov(mes, 16, 11, "GASTO", 120_000 + extra * 8000, "Mercado quincenal", "Alimentación")
    mov(mes, 18, 14, "GASTO", 45_000, "Droguería", "Salud")
    mov(mes, 20, 13, "GASTO", 19_500, "Almuerzo corrido", "Alimentación")
    mov(mes, 22, 20, "GASTO", 15_900, "Spotify", "Entretenimiento")
    mov(mes, 25, 10, "GASTO", 58_000, "Fotocopias y libros", "Educación")
    mov(mes, 27, 17, "GASTO", 30_000, "Taxi a casa", "Transporte")
mov(10, 28, 9, "INGRESO", 150_000, "Venta de apuntes", "Ventas")
mov(11, 29, 9, "INGRESO", 250_000, "Bonificación por desempeño", "Bonificaciones")
# Diciembre hasta el día 8
mov(12, 1, 8, "INGRESO", 2_000_000, "Salario mensual", "Salario")
mov(12, 2, 13, "GASTO", 19_000, "Almuerzo corrido", "Alimentación")
mov(12, 2, 18, "GASTO", 118_000, "Mercado de la semana", "Alimentación")
mov(12, 3, 7, "GASTO", 24_000, "Bus ida y vuelta", "Transporte")
mov(12, 4, 20, "GASTO", 129_000, "Factura de energía", "Servicios públicos")
mov(12, 5, 12, "GASTO", 22_000, "Almuerzo en la universidad", "Alimentación")
mov(12, 5, 19, "GASTO", 35_000, "Cine", "Entretenimiento")
mov(12, 6, 9, "GASTO", 65_000, "Recarga tarjeta de transporte", "Transporte")
mov(12, 7, 14, "GASTO", 150_000, "Mercado quincenal", "Alimentación")
mov(12, 7, 18, "GASTO", 28_500, "Droguería", "Salud")
mov(12, 8, 12, "GASTO", 52_000, "Almuerzo y cena con amigos", "Alimentación")


def main():
    crear_base_si_no_existe()
    Base.metadata.create_all(engine)
    db = SessionLocal()
    viejo = db.query(models.Usuario).filter_by(correo=CORREO).first()
    if viejo:  # las claves foráneas borran en cascada todos sus datos
        db.delete(viejo)
        db.commit()
    h, sal = seguridad.hash_contrasena(CLAVE)
    u = models.Usuario(nombre="Roux Raggio", correo=CORREO, contrasena_hash=h, sal=sal,
                       fecha_registro=datetime(2026, 9, 1, 8, 0))
    db.add(u)
    db.flush()
    crear_datos_iniciales(db, u.id)
    db.flush()
    cats = {(c.nombre, c.tipo): c for c in db.query(models.Categoria).filter_by(usuario_id=u.id)}
    for mes, dia, hora, tipo, monto, desc, cat in M:
        db.add(models.Movimiento(usuario_id=u.id, tipo=tipo, monto=monto, descripcion=desc,
                                 fecha=datetime(2026, mes, dia, hora, 0), origen="MANUAL",
                                 categoria_id=cats[(cat, tipo)].id))
    db.add(models.Meta(usuario_id=u.id, categoria_id=cats[("Alimentación", "GASTO")].id, limite=450_000))
    for hash_, banco, tipo, monto, comercio, hora, dig, cat in (
            ("seed-1", "Banco A", "COMPRA", 85_400, "SUPERMERCADO CENTRAL", 12, "4821", "Alimentación"),
            ("seed-2", "Billetera B", "PAGO", 14_900, "APP DE TRANSPORTE", 8, "1290", "Transporte"),
            ("seed-3", "Banco A", "COMPRA", 26_900, "NETFLIX.COM", 22, "4821", "Entretenimiento")):
        db.add(models.Detectado(usuario_id=u.id, hash=hash_, banco=banco, tipo_movimiento=tipo,
                                monto=monto, comercio=comercio, fecha=datetime(2026, 12, 8, hora, 0),
                                ultimos_digitos=dig, estado="POR_REVISAR",
                                categoria_id=cats[(cat, "GASTO")].id))
    db.commit()
    print(f"Usuario listo: {CORREO} / {CLAVE}  ({len(M)} movimientos)")


if __name__ == "__main__":
    main()
