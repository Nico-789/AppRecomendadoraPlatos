import json

from openai import OpenAI

from config.settings import settings


class ZenService:
    """
    Servicio de integración con Zen de Open Code para generación de recetas con IA.
    Usa la API compatible con OpenAI para generar recetas completas basadas en ingredientes.
    """

    def __init__(self):
        self.client = OpenAI(
            api_key=settings.ZEN_API_KEY,
            base_url=settings.ZEN_BASE_URL
        )
        self.model = settings.ZEN_MODEL

    def generar_receta(self, ingredientes: list) -> dict:
        """
        Genera una receta completa basada en los ingredientes proporcionados.

        Args:
            ingredientes: Lista de ingredientes disponibles.

        Returns:
            Diccionario con nombre, ingredientes (con cantidades), pasos y tiempo_preparacion.
        """
        ingredientes_str = ", ".join(ingredientes)

        prompt = (
            f"Genera una receta completa usando principalmente estos ingredientes: {ingredientes_str}.\n"
            "Responde ÚNICAMENTE con un JSON válido con la siguiente estructura exacta:\n"
            "{\n"
            '    "nombre": "nombre del plato",\n'
            '    "ingredientes": [\n'
            '        {"nombre": "ingrediente", "cantidad": "cantidad específica"}\n'
            "    ],\n"
            '    "pasos": [\n'
            '        "paso 1 detallado",\n'
            '        "paso 2 detallado"\n'
            "    ],\n"
            '    "tiempo_preparacion": "X minutos"\n'
            "}\n"
            "No incluyas texto adicional, solo el JSON."
        )

        response = self.client.chat.completions.create(
            model=self.model,
            messages=[
                {
                    "role": "system",
                    "content": (
                        "Eres un chef experto que genera recetas detalladas y deliciosas. "
                        "Siempre respondes con JSON válido."
                    )
                },
                {
                    "role": "user",
                    "content": prompt
                }
            ],
            temperature=0.7
        )

        content = response.choices[0].message.content.strip()

        # Limpiar el contenido si viene envuelto en bloque de código markdown
        if content.startswith("```"):
            parts = content.split("```")
            # El JSON está en el segundo bloque
            content = parts[1]
            if content.startswith("json"):
                content = content[4:]
            content = content.strip()

        try:
            return json.loads(content)
        except json.JSONDecodeError as e:
            raise ValueError(
                f"La IA devolvió una respuesta con formato inválido: {e}. "
                f"Contenido recibido: {content[:200]}"
            )
