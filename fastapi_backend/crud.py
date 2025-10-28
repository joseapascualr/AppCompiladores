from sqlalchemy.orm import Session
from models import Usuario, Empleado
from schemas import UsuarioCreate, EmpleadoCreate
import bcrypt # Usaremos esta librería para todo

def autenticar_usuario(db: Session, username: str, password: str):
    """
    Autentica un usuario. Usa bcrypt para verificar la contraseña.
    """
    user = db.query(Usuario).filter(Usuario.username == username).first()
    if not user:
        return None
    
    # Compara la contraseña enviada con el hash guardado en la DB
    password_bytes = password.encode('utf-8')
    stored_hash_bytes = user.password.encode('utf-8')
    
    if bcrypt.checkpw(password_bytes, stored_hash_bytes):
        return user
    else:
        return None

def crear_usuario(db: Session, user: UsuarioCreate):
    """
    Crea un nuevo usuario, hasheando la contraseña con bcrypt.
    """
    password_bytes = user.password.encode('utf-8')
    hashed_password = bcrypt.hashpw(password_bytes, bcrypt.gensalt())
    
    db_user = Usuario(username=user.username, password=hashed_password.decode('utf-8'))
    db.add(db_user)
    db.commit()
    db.refresh(db_user)
    return db_user

def actualizar_password(db: Session, username: str, new_password: str):
    """
    Actualiza la contraseña de un usuario.
    """
    user = db.query(Usuario).filter(Usuario.username == username).first()
    if not user:
        return None

    password_bytes = new_password.encode('utf-8')
    hashed_password = bcrypt.hashpw(password_bytes, bcrypt.gensalt())
    user.password = hashed_password.decode('utf-8')
    
    db.commit()
    db.refresh(user)
    return user

# --- Funciones de Empleados (sin cambios) ---

def crear_empleado(db: Session, emp: EmpleadoCreate):
    e = Empleado(nombre=emp.nombre, puesto=emp.puesto, salario=emp.salario)
    db.add(e)
    db.commit()
    db.refresh(e)
    return e

def listar_empleados(db: Session):
    return db.query(Empleado).all()

def obtener_empleado(db: Session, emp_id: int):
    return db.query(Empleado).filter(Empleado.id == emp_id).first()

def actualizar_empleado(db: Session, emp_id: int, data: EmpleadoCreate):
    emp = db.query(Empleado).filter(Empleado.id == emp_id).first()
    if not emp:
        return None
    emp.nombre = data.nombre
    emp.puesto = data.puesto
    emp.salario = data.salario
    db.commit()
    db.refresh(emp)
    return emp

def eliminar_empleado(db: Session, emp_id: int):
    emp = db.query(Empleado).filter(Empleado.id == emp_id).first()
    if emp:
        db.delete(emp)
        db.commit()
    return emp
