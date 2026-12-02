package cl.oyl.catalogo;

public record FichaProducto(long id, String nombre, String categoria, String descripcion,
                            String presentacion, int precio, int stock, boolean activo) {}
