# Reglas de ofuscacion/optimizacion para la version release.
# Para la Etapa 1 se mantiene la configuracion por defecto.

# Conservar el conector MySQL (se accede por reflexion al registrar el driver).
-keep class com.mysql.** { *; }
-dontwarn com.mysql.**
