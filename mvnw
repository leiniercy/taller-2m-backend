#!/bin/sh
# ----------------------------------------------------------------------------
# Licensed to the Apache Software Foundation (ASF) under one
# or more contributor license agreements.  See the NOTICE file
# distributed with this work for additional information
# regarding copyright ownership.  The ASF licenses this file
# to you under the Apache License, Version 2.0 (the
# "License"); you may not use this file except in compliance
# with the License.  You may obtain a copy of the License at
#
#    https://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing,
# software distributed under the License is distributed on an
# "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
# KIND, either express or implied.  See the License for the
# specific language governing permissions and limitations
# under the License.
# ----------------------------------------------------------------------------

# ----------------------------------------------------------------------------
# Maven Start Up Batch script
#
# Required ENV vars:
# ------------------
#   JAVA_HOME - location of a JDK home dir
#
# Optional ENV vars
# -----------------
#   M2_HOME - location of maven2's installed home dir
#

# Resolver la ruta de JAVA_HOME, manejando espacios en el camino
if [ -z "$JAVA_HOME" ]; then
  javaExecutable="$(which javac)"
  if [ -n "$javaExecutable" ] && [ "$(expr "$javaExecutable" : '\([^ ]*\)')" != "no" ]; then
    javaHome="$(dirname "$javaExecutable")"
    JAVA_HOME="$javaHome"
  fi
fi

# Si JAVA_HOME no está configurado, intentar usar la instalación JDK 17 del sistema
if [ -z "$JAVA_HOME" ] || [ ! -d "$JAVA_HOME" ]; then
  # Intentar rutas comunes en Windows
  for path in "/c/Program Files/Microsoft/jdk-17.0.19.10-hotspot" "/c/Program Files/Java/jdk1.8.0_*" "/usr/lib/jvm"; do
    if [ -d "$path" ]; then
      JAVA_HOME="$path"
      break
    fi
  done
fi

# Para Mingw, asegurar que las rutas estén en formato UNIX antes de cualquier cosa
if [ -n "$MSYSTEM" ]; then
  [ -n "$JAVA_HOME" ] && JAVA_HOME="$(cd "$JAVA_HOME" 2>/dev/null && pwd || echo "$JAVA_HOME")"
fi

JAVA_HOME="$(cd "$JAVA_HOME" 2>/dev/null && pwd)"

# Reiniciar si el directorio no existe
if [ ! -d "$JAVA_HOME" ]; then
  echo "Error: JAVA_HOME no configurado correctamente a $JAVA_HOME"
  exit 1
fi

# ----------------------------------------------------------------------------
# Startup the application
# ----------------------------------------------------------------------------
cd "$(dirname "$0")/.."

LASS_VERSION="3"

if [ -n "$MAVEN_SKIP_RUNNING" ]; then
    exit 0
fi

# UNX_PATH para Windows Git Bash
UNX_PATH=1

export JAVA_HOME

LS="$JAVA_HOME/bin/java"

if [ ! -x "$LS" ]; then
  LS="$(which java)"
fi

export JAVA_TOOL_OPTIONS="-Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8"

 CLASSPATH=""

# Para Mingw, asegurar que las rutas estén en formato UNIX
if $mingw ; then
  [ -n "$M2_HOME" ] && M2_HOME="$(cd "$M2_HOME"; pwd)"
  [ -n "$JAVA_HOME" ] && JAVA_HOME="$(cd "$JAVA_HOME"; pwd)"
fi

# Para Mingw, asegurar que las rutas estén en formato UNIX antes de ejecutar
if $mingw ; then
  [ -n "$CLASSPATH" ] && CLASSPATH="$(cd "$CLASSPATH" 2>/dev/null; cygpath --path --unix "$CLASSPATH")"
fi

if [ -n "$MAVEN_OUTER_CLASSPATH" ]; then
  CLASSPATH="$MAVEN_OUTER_CLASSPATH:$CLASSPATH"
else
  # Cargar classpath desde settings.local
  if [ -r "$HOME/.m2/settings.local.script" ]; then
    . "$HOME/.m2/settings.local.script"
  fi
fi

LIBDIR="$JAVA_HOME/jre/lib"

if [ -d "$JAVA_HOME/jre" ]; then
  LIBDIR="$JAVA_HOME/jre/lib"
fi

if [ -d "$JAVA_HOME/lib" ]; then
  LIBDIR="$JAVA_HOME/lib"
fi

if [ -n "$MAVEN_DEFAULT_JAVA" ]; then
  JAVA_HOME="$MAVEN_DEFAULT_JAVA"
fi

LIB="$LIBDIR"

if [ -n "$MAVEN_BOOT" ]; then
  LIB="$MAVEN_BOOT"
fi

CLASSPATH="$LIB/client.jar:$CLASSPATH"

# Cargar propiedades de configuración local
if [ -r "$HOME/.m2/settings.local" ]; then
  . "$HOME/.m2/settings.local"
fi

# Ejecutar Maven
LAUNCH_SIZE="3"

if [ -n "$MAVEN_PROXY" ]; then
  LAUNCH_SIZE="4"
fi

# Mantener compatibilidad con los argumentos pasados
LAUNCH_COMMAND="\"$LS\""

LAUNCH_DIRECT="1"

# Paso de argumentos a Maven
if [ -n "$*" ]; then
  LAUNCH_COMMAND="$LAUNCH_COMMAND $*"
fi

eval $LAUNCH_COMMAND