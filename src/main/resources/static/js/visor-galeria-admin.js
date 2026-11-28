document.addEventListener("DOMContentLoaded", function () {

    let fotoPrincipal = document.getElementById("fotoPrincipal");
    let miniaturas = document.querySelectorAll(".miniatura-btn");

    let botonGaleria = document.getElementById("abrirGaleria");
    let modalGaleria = document.getElementById("modalGaleria");
    let carruselGaleria = document.getElementById("carruselGaleria");

    if (fotoPrincipal && miniaturas.length > 0) {

        miniaturas.forEach(function (miniaturaPulsada) {

            miniaturaPulsada.addEventListener("click", function () {

                fotoPrincipal.src = miniaturaPulsada.dataset.src;
                fotoPrincipal.alt = miniaturaPulsada.dataset.alt;

                miniaturas.forEach(function (miniatura) {

                    let esImagenPulsada = miniatura === miniaturaPulsada;

                    miniatura.classList.toggle("activa", esImagenPulsada);
                    miniatura.setAttribute("aria-pressed", String(esImagenPulsada));

                });
            });
        });
    }

    if (modalGaleria && carruselGaleria) {
        let modal = bootstrap.Modal.getOrCreateInstance(modalGaleria);
        let carrusel = bootstrap.Carousel.getOrCreateInstance(carruselGaleria);

        function abrirGaleriaEnImagenActual() {
            let imagenesGaleria = carruselGaleria.querySelectorAll(".carousel-item img");
            let indiceImagenActual = 0;

            imagenesGaleria.forEach(function (imagen, indice) {
                if (imagen.src === fotoPrincipal.src) {
                    indiceImagenActual = indice;
                }
            });

            carrusel.to(indiceImagenActual);
            modal.show();
        }

        if (botonGaleria) {
            botonGaleria.addEventListener("click", function () {
                abrirGaleriaEnImagenActual();
            });
        }

        if (fotoPrincipal && fotoPrincipal.dataset.galeriaDisponible === "true") {
            fotoPrincipal.style.cursor = "pointer";
            fotoPrincipal.addEventListener("click", function () {
                abrirGaleriaEnImagenActual();
            });
        }
    }

    if (carruselGaleria && fotoPrincipal) {

        carruselGaleria.addEventListener("slid.bs.carousel", function () {

            let imagenActiva = carruselGaleria.querySelector(".carousel-item.active img");

            if (imagenActiva) {

                fotoPrincipal.src = imagenActiva.src;
                fotoPrincipal.alt = imagenActiva.alt;

                miniaturas.forEach(function (miniatura) {

                    let esImagenActiva = false;
                    let imagenMiniatura = miniatura.querySelector("img");

                    if (imagenMiniatura.src === imagenActiva.src) {
                        esImagenActiva = true;
                    }

                    if (esImagenActiva) {
                        miniatura.classList.add("activa");
                        miniatura.setAttribute("aria-pressed", "true");
                    } else {
                        miniatura.classList.remove("activa");
                        miniatura.setAttribute("aria-pressed", "false");
                    }

                });
            }
        });
    }
});
