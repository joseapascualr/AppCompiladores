# seed_user.py
from database import get_db
import crud
from schemas import UsuarioCreate

def run():
    db = next(get_db())
    # cámbialos si quieres
    user = UsuarioCreate(username="admin", password="1234")
    try:
        crud.crear_usuario(db, user)
        print("Usuario creado: admin / 1234")
    except Exception as e:
        print("Posiblemente ya existe. Detalle:", e)

if __name__ == "__main__":
    run()
