FROM postgres:16

RUN apt-get update && apt-get install -y \
    python3 \
    python3-pip \
    postgresql-plpython3-16 \
    pgxnclient \
    build-essential \
    postgresql-server-dev-16 \
    && pip3 install --break-system-packages faker \
    && pgxn install postgresql_faker \
    && rm -rf /var/lib/apt/lists/*