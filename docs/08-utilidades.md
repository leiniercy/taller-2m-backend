# 08 — Utilidades y Excepciones

## Utilidades (`tallerM2.utils`)

| Clase | Propósito |
|---|---|
| `EmailSenderService` | Envío simple via `JavaMailSender` (SMTP Nauta). `sendSimpleEmail(to, subject, body)`. |
| `MinioAdapter` | Wrapper sobre `MinioClient`: uploadFile, getFile, deleteFile, getAllBuckets. |
| `Util` | Métodos auxiliares: `encrypteMe()` (BCrypt), `generarClave(int)` (rand chars), `convertToDto()`, `ConsoleLog()`. |
| `Util` | Método `generarClave(8)` usado por `AuthController.sendEmail` para password reset. |

## Excepciones
| Excepción | Ruta | Código HTTP | Significado |
|---|---|---|---|
| `ValueNotFound` | `exceptions.custom.ValueNotFound` | 404 | Recurso no existe (ej. sell por id). |
| `BadRequest` | `exceptions.custom.BadRequest` | 400 | Solicitud inválida, validaciones. |
| `Conflict` | `exceptions.custom.Conflict` | 409 | Conflicto (ej. username/email ya existe). |
| `ErrorObject` | `exceptions.ErrorObject` | 200 (en body) | Estructura de error con `errorCode` + `errorDescription`. |

## ErrorHandler (`@RestControllerAdvice`)
Maneja todas las excepciones del proyecto:
- `accessDenied` → 403.
- `ConstraintViolationException` → 422 con mensajes de cada constraint.
- `ValueNotFound` → 404.
- `BadRequest` → 400.
- `Conflict` → 409.

## Seguridad mail (`application.properties`)
- `spring.mail.host=smtp.nauta.cu`, `port=25`, username/password (EMAIL/PASSWORD placeholders).
- TLS enable=true, auth=true.