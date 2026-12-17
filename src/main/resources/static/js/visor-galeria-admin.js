document.addEventListener("DOMContentLoaded", function () {
    let fotoPrincipal = document.getElementById("fotoPrincipal");
    let miniaturas = document.querySelectorAll(".miniatura-btn");

    let botonGaleria = document.getElementById("abrirGaleria");
    let modalGaleria = document.getElementById("modalGaleria");
    let carruselGaleria = document.getElementById("carruselGaleria");

    if (fotoPrincipal && miniaturas.length > 0) {
        for (let miniaturaPulsada of miniaturas) {
            miniaturaPulsada.addEventListener("click", function () {
                fotoPrincipal.src = miniaturaPulsada.dataset.src;
                fotoPrincipal.alt = miniaturaPulsada.dataset.alt;

                for (let miniatura of miniaturas) {
                    if (miniatura === miniaturaPulsada) {
                        miniatura.classList.add("activa");
                        miniatura.setAttribute("aria-pressed", "true");
                    } else {
                        miniatura.classList.remove("activa");
                        miniatura.setAttribute("aria-pressed", "false");
                    }
                }
            });
        }
    }

    if (modalGaleria && carruselGaleria) {
        let modal = bootstrap.Modal.getOrCreateInstance(modalGaleria);
        let carrusel = bootstrap.Carousel.getOrCreateInstance(carruselGaleria);

        function abrirGaleriaEnImagenActual() {
            let imagenesGaleria = carruselGaleria.querySelectorAll(".carousel-item img");
            let indiceImagenActual = 0;
            let indiceActual = 0;

            for (let imagen of imagenesGaleria) {
                if (imagen.src === fotoPrincipal.src) {
                    indiceImagenActual = indiceActual;
                }
                indiceActual = indiceActual + 1;
            }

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

                for (let miniatura of miniaturas) {
                    let imagenMiniatura = miniatura.querySelector("img");
                    if (imagenMiniatura && imagenMiniatura.src === imagenActiva.src) {
                        miniatura.classList.add("activa");
                        miniatura.setAttribute("aria-pressed", "true");
                    } else {
                        miniatura.classList.remove("activa");
                        miniatura.setAttribute("aria-pressed", "false");
                    }
                }
            }
        });
    }
});