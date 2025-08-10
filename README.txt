Descripción: Programa que detecta fraudes en una serie de transacciones de un archivo .csv con el siguiente formato: ID,Cliente,Fecha,Monto,Moneda
Por ejemplo: 1,Ana,2023-10-29,69413.57,USD

El programa lee las transacciones de un archivo .csv repartiendo el contenido en partes iguales para el número de procesos que se le indiquen.
Si el monto es superior a 50.000€, se genera una alerta por fraude.
Al final, el programa genera un archivo .txt con las alertas por fraude y un archivo .csv con todas las transacciones convertidas a € y con una alerta al final de cada fraude.

Fecha: 09/10/2024