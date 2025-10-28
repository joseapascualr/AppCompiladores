from sqlalchemy import create_engine
from sqlalchemy.ext.declarative import declarative_base
from sqlalchemy.orm import sessionmaker
import os
import bcrypt as bcrypt_module # Importar aquí para usarlo consistentemente

# --- LÓGICA DE RUTA ABSOLUTA (CORRECTA) ---
_basedir = os.path.abspath(os.path.dirname(__file__))
DATABASE_URL = f"sqlite:///{os.path.join(_basedir, 'employees.db')}"
# --- FIN DE LA LÓGICA DE RUTA ---

engine = create_engine(DATABASE_URL, connect_args={"check_same_thread": False})
SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)
Base = declarative_base()

# Variable para asegurar que la inicialización solo ocurra una vez
_db_initialized = False

def init_database():
    """
    Crea las tablas y el usuario admin por defecto si la base de datos no existe o está vacía.
    """
    global _db_initialized
    if _db_initialized:
        return

    print("[DB] Inicializando base de datos...")
    Base.metadata.create_all(bind=engine)
    
    db = SessionLocal()
    try:
        from models import Usuario
        # Comprueba si ya existe algún usuario
        existing_user = db.query(Usuario).first()
        if not existing_user:
            print("[DB] La base de datos está vacía. Creando usuario por defecto 'admin'...")
            password_bytes = "admin123".encode('utf-8')
            hashed_password = bcrypt_module.hashpw(password_bytes, bcrypt_module.gensalt())
            
            default_user = Usuario(
                username="admin",
                password=hashed_password.decode('utf-8')
            )
            db.add(default_user)
            db.commit()
            print("[DB] ¡Usuario 'admin' creado con la contraseña 'admin123'!")
        else:
            print("[DB] La base de datos ya contiene usuarios. No se crea el usuario por defecto.")
    finally:
        db.close()
        _db_initialized = True

def get_db():
    # Asegura que la DB esté inicializada antes de la primera petición
    init_database()
    
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()

