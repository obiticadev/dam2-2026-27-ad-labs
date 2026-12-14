-- Esquema y datos iniciales para ejecutar cualquiera de los tres ejercicios.
-- Cada sentencia termina en ';' al final de una línea.

CREATE TABLE Profesor (
    Id INTEGER PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    ape1 VARCHAR(50) NOT NULL,
    ape2 VARCHAR(50)
);

CREATE TABLE CorreoElectronico (
    IdCorreo INTEGER PRIMARY KEY,
    DireccionCorreo VARCHAR(150) NOT NULL,
    IdProfesor INTEGER NOT NULL,
    FOREIGN KEY (IdProfesor) REFERENCES Profesor(Id)
);

INSERT INTO Profesor (Id, nombre, ape1, ape2) VALUES
    (1, 'Ana', 'García', 'López'),
    (2, 'Luis', 'Martín', 'Pérez'),
    (3, 'Marta', 'García', 'Alonso'),
    (4, 'Pablo', 'Ruiz', 'Díaz');

INSERT INTO CorreoElectronico (IdCorreo, DireccionCorreo, IdProfesor) VALUES
    (101, 'ana.garcia@centro.example', 1),
    (102, 'ana.tutoria@centro.example', 1),
    (103, 'luis.martn@centro.example', 2),
    (104, 'marta.garcia@centro.example', 3);
