/**
 * Confirmación para acciones destructivas (eliminar productos, cerrar sesión
 * cuando corresponda). Se mantiene en un archivo externo para cumplir con la
 * política de seguridad de contenido (CSP) del proyecto.
 */
(function () {
    "use strict";

    document.addEventListener("DOMContentLoaded", function () {
        var formularios = document.querySelectorAll("form[data-confirm]");
        formularios.forEach(function (formulario) {
            formulario.addEventListener("submit", function (evento) {
                var mensaje = formulario.getAttribute("data-confirm");
                if (mensaje && !window.confirm(mensaje)) {
                    evento.preventDefault();
                }
            });
        });
    });
})();
