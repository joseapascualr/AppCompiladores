from pydantic import BaseModel

# Usuarios
class UsuarioBase(BaseModel):
    username: str

class UsuarioCreate(UsuarioBase):
    password: str

class UsuarioLogin(UsuarioBase):
    password: str

class Usuario(BaseModel):
    id: int
    username: str
    class Config:
        orm_mode = True

class TokenResponse(BaseModel):
    access_token: str
    token_type: str

class ChangePasswordRequest(BaseModel):
    new_password: str

# Empleados
class EmpleadoBase(BaseModel):
    nombre: str
    puesto: str
    salario: int

class EmpleadoCreate(EmpleadoBase):
    pass

class Empleado(EmpleadoBase):
    id: int
    class Config:
        orm_mode = True
