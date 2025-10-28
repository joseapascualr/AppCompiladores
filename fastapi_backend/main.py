from fastapi import FastAPI, Depends, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from sqlalchemy.orm import Session

# Importaciones corregidas y en líneas separadas
from database import get_db
from auth import create_access_token, get_current_user
import crud
import models
import schemas

# La inicialización de la DB se hace ahora dentro de get_db()
# No es necesario llamar a create_all() aquí

app = FastAPI(title="Employees API")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

@app.post("/auth/login", response_model=schemas.TokenResponse)
def auth_login(usuario: schemas.UsuarioLogin, db: Session = Depends(get_db)):
    user = crud.autenticar_usuario(db, usuario.username, usuario.password)
    if not user:
        raise HTTPException(status_code=401, detail="Credenciales inválidas")
    access_token = create_access_token(data={"sub": user.username})
    return {"access_token": access_token, "token_type": "bearer"}

@app.post("/auth/register", response_model=schemas.Usuario)
def auth_register(user: schemas.UsuarioCreate, db: Session = Depends(get_db)):
    exists = db.query(models.Usuario).filter(models.Usuario.username == user.username).first()
    if exists:
        raise HTTPException(status_code=409, detail="Usuario ya existe")
    return crud.crear_usuario(db, user)

@app.put("/auth/change-password")
def auth_change_password(req: schemas.ChangePasswordRequest,
                         db: Session = Depends(get_db),
                         username: str = Depends(get_current_user)):
    updated = crud.actualizar_password(db, username, req.new_password)
    if not updated:
        raise HTTPException(status_code=404, detail="Usuario no encontrado")
    return {"message": "Contraseña actualizada"}

# --- Empleados ---
@app.post("/empleados/", response_model=schemas.Empleado)
def crear_empleado(emp: schemas.EmpleadoCreate, db: Session = Depends(get_db), _: str = Depends(get_current_user)):
    return crud.crear_empleado(db, emp)

@app.get("/empleados/", response_model=list[schemas.Empleado])
def listar_empleados(db: Session = Depends(get_db), _: str = Depends(get_current_user)):
    return crud.listar_empleados(db)

@app.put("/empleados/{emp_id}", response_model=schemas.Empleado)
def actualizar_empleado(emp_id: int, emp: schemas.EmpleadoCreate, db: Session = Depends(get_db), _: str = Depends(get_current_user)):
    actualizado = crud.actualizar_empleado(db, emp_id, emp)
    if not actualizado:
        raise HTTPException(status_code=404, detail="Empleado no encontrado")
    return actualizado

@app.delete("/empleados/{emp_id}")
def eliminar_empleado(emp_id: int, db: Session = Depends(get_db), _: str = Depends(get_current_user)):
    emp = crud.eliminar_empleado(db, emp_id)
    if not emp:
        raise HTTPException(status_code=404, detail="Empleado no encontrado")
    return {"mensaje": "Empleado eliminado correctamente"}