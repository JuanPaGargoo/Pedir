from flask import Flask, request, jsonify
from flask_cors import CORS
from flask_sqlalchemy import SQLAlchemy
from datetime import datetime
import requests
import os
import random

app = Flask(__name__)
CORS(app)

# Configuración PostgreSQL (nueva base pedir_db)
app.config["SQLALCHEMY_DATABASE_URI"] = os.environ.get("DATABASE_URL", "postgresql+pg8000://postgres:postgres@localhost:5432/pedir_db")
app.config["SQLALCHEMY_TRACK_MODIFICATIONS"] = False

db = SQLAlchemy(app)

MEALDB_BASE = "https://www.themealdb.com/api/json/v1/1"


# ==================== MODELOS ====================

class Producto(db.Model):
    __tablename__ = "productos"
    id = db.Column(db.Integer, primary_key=True)
    nombre = db.Column(db.String(200), nullable=False)
    categoria = db.Column(db.String(100), nullable=False)
    imagen_url = db.Column(db.String(500), nullable=False)
    descripcion = db.Column(db.String(500), default="")
    precio_base = db.Column(db.Float, nullable=False)
    activo = db.Column(db.Boolean, default=True)

    tamanios = db.relationship("Tamanio", backref="producto", lazy=True, cascade="all, delete-orphan")
    extras = db.relationship("Extra", backref="producto", lazy=True, cascade="all, delete-orphan")

    def to_dict(self):
        return {
            "id": self.id,
            "nombre": self.nombre,
            "categoria": self.categoria,
            "imagen_url": self.imagen_url,
            "descripcion": self.descripcion,
            "precio_base": self.precio_base,
            "activo": self.activo
        }

    def to_dict_with_details(self):
        d = self.to_dict()
        d["tamanios"] = [t.to_dict() for t in self.tamanios]
        d["extras"] = [e.to_dict() for e in self.extras]
        return d


class Tamanio(db.Model):
    __tablename__ = "tamanios"
    id = db.Column(db.Integer, primary_key=True)
    nombre = db.Column(db.String(50), nullable=False)
    multiplicador = db.Column(db.Float, nullable=False)
    producto_id = db.Column(db.Integer, db.ForeignKey("productos.id"), nullable=False)

    def to_dict(self):
        return {
            "id": self.id,
            "nombre": self.nombre,
            "multiplicador": self.multiplicador,
            "producto_id": self.producto_id
        }


class Extra(db.Model):
    __tablename__ = "extras"
    id = db.Column(db.Integer, primary_key=True)
    nombre = db.Column(db.String(100), nullable=False)
    precio = db.Column(db.Float, nullable=False)
    producto_id = db.Column(db.Integer, db.ForeignKey("productos.id"), nullable=False)

    def to_dict(self):
        return {
            "id": self.id,
            "nombre": self.nombre,
            "precio": self.precio,
            "producto_id": self.producto_id
        }


class Pedido(db.Model):
    __tablename__ = "pedidos"
    id = db.Column(db.Integer, primary_key=True)
    fecha = db.Column(db.DateTime, default=datetime.utcnow)
    total = db.Column(db.Float, nullable=False)
    estado = db.Column(db.String(50), default="Recibido")
    nombre_cliente = db.Column(db.String(200), nullable=False)
    telefono = db.Column(db.String(20), nullable=False)

    items = db.relationship("PedidoItem", backref="pedido", lazy=True, cascade="all, delete-orphan")

    def to_dict(self):
        return {
            "id": self.id,
            "fecha": self.fecha.isoformat(),
            "total": self.total,
            "estado": self.estado,
            "nombre_cliente": self.nombre_cliente,
            "telefono": self.telefono
        }

    def to_dict_with_items(self):
        d = self.to_dict()
        d["items"] = [item.to_dict() for item in self.items]
        return d


class PedidoItem(db.Model):
    __tablename__ = "pedido_items"
    id = db.Column(db.Integer, primary_key=True)
    pedido_id = db.Column(db.Integer, db.ForeignKey("pedidos.id"), nullable=False)
    producto_id = db.Column(db.Integer, db.ForeignKey("productos.id"), nullable=False)
    tamanio_id = db.Column(db.Integer, db.ForeignKey("tamanios.id"), nullable=False)
    extras_ids = db.Column(db.String(200), default="")
    personalizacion = db.Column(db.String(500), default="")
    precio_unitario = db.Column(db.Float, nullable=False)

    producto = db.relationship("Producto")
    tamanio = db.relationship("Tamanio")

    def to_dict(self):
        return {
            "id": self.id,
            "producto": self.producto.to_dict() if self.producto else None,
            "tamanio": self.tamanio.to_dict() if self.tamanio else None,
            "extras": self.extras_ids,
            "personalizacion": self.personalizacion,
            "precio_unitario": self.precio_unitario
        }


# ==================== SEED DE DATOS ====================

def seed_productos():
    if Producto.query.first() is not None:
        return

    try:
        r = requests.get(f"{MEALDB_BASE}/search.php?s=", timeout=15)
        data = r.json()
        meals = data.get("meals", []) or []

        # Limitamos a 15 productos para no sobrecargar
        for meal in meals[:15]:
            precio = round(random.uniform(50, 200), 2)
            producto = Producto(
                nombre=meal["strMeal"],
                categoria=meal.get("strCategory", "General"),
                imagen_url=meal["strMealThumb"],
                descripcion=f"Delicioso {meal['strMeal']} de {meal.get('strArea', 'varios')}.",
                precio_base=precio,
                activo=True
            )
            db.session.add(producto)
            db.session.flush()

            # Crear tamaños
            tamanios = [
                ("Chico", 0.8),
                ("Mediano", 1.0),
                ("Grande", 1.3)
            ]
            for nombre, mult in tamanios:
                db.session.add(Tamanio(nombre=nombre, multiplicador=mult, producto_id=producto.id))

            # Crear extras
            extras_disponibles = [
                ("Queso extra", 15.0),
                ("Tocino", 20.0),
                ("Guacamole", 25.0),
                ("Papas fritas", 30.0)
            ]
            for nombre, precio_extra in extras_disponibles:
                db.session.add(Extra(nombre=nombre, precio=precio_extra, producto_id=producto.id))

        db.session.commit()
        print("✅ Seed completado: productos, tamaños y extras cargados desde TheMealDB")
    except Exception as e:
        db.session.rollback()
        print(f"⚠️ Error en seed: {e}")


# ==================== ENDPOINTS ====================

@app.route("/api/ping", methods=["GET"])
def ping():
    return jsonify({"status": "ok"})


@app.route("/api/categorias", methods=["GET"])
def listar_categorias():
    try:
        categorias = db.session.query(Producto.categoria).distinct().all()
        return jsonify({"categorias": [c[0] for c in categorias]})
    except Exception as e:
        return jsonify({"error": str(e)}), 500


@app.route("/api/productos", methods=["GET"])
def listar_productos():
    categoria = request.args.get("categoria")
    try:
        query = Producto.query.filter_by(activo=True)
        if categoria:
            query = query.filter_by(categoria=categoria)
        productos = query.all()
        return jsonify({"productos": [p.to_dict() for p in productos]})
    except Exception as e:
        return jsonify({"error": str(e)}), 500


@app.route("/api/productos/<int:id>", methods=["GET"])
def detalle_producto(id):
    try:
        producto = Producto.query.get(id)
        if not producto:
            return jsonify({"error": "Producto no encontrado"}), 404
        return jsonify(producto.to_dict_with_details())
    except Exception as e:
        return jsonify({"error": str(e)}), 500


@app.route("/api/pedidos", methods=["POST"])
def crear_pedido():
    data = request.get_json()
    try:
        pedido = Pedido(
            total=data.get("total", 0),
            estado="Recibido",
            nombre_cliente=data.get("nombre_cliente", ""),
            telefono=data.get("telefono", "")
        )
        db.session.add(pedido)
        db.session.flush()

        for item in data.get("items", []):
            db.session.add(PedidoItem(
                pedido_id=pedido.id,
                producto_id=item["producto_id"],
                tamanio_id=item["tamanio_id"],
                extras_ids=",".join(map(str, item.get("extras_ids", []))),
                personalizacion=item.get("personalizacion", ""),
                precio_unitario=item["precio_unitario"]
            ))

        db.session.commit()
        return jsonify({"mensaje": "Pedido creado", "pedido_id": pedido.id, "total": pedido.total}), 201
    except Exception as e:
        db.session.rollback()
        return jsonify({"error": str(e)}), 500


@app.route("/api/pedidos", methods=["GET"])
def listar_pedidos():
    try:
        pedidos = Pedido.query.order_by(Pedido.fecha.desc()).all()
        return jsonify({"pedidos": [p.to_dict() for p in pedidos]})
    except Exception as e:
        return jsonify({"error": str(e)}), 500


@app.route("/api/pedidos/<int:id>", methods=["GET"])
def detalle_pedido(id):
    try:
        pedido = Pedido.query.get(id)
        if not pedido:
            return jsonify({"error": "Pedido no encontrado"}), 404
        return jsonify(pedido.to_dict_with_items())
    except Exception as e:
        return jsonify({"error": str(e)}), 500


# ==================== INICIO ====================

if __name__ == "__main__":
    with app.app_context():
        db.create_all()
        seed_productos()
    app.run(host="0.0.0.0", port=5001, debug=True)
