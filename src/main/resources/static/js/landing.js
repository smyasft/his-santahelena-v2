/* Página de aterrizaje · animaciones e interacciones */
(function () {
    'use strict';
    var reducido = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

    // Barra de navegación sólida al bajar
    var nav = document.getElementById('nav');
    function navSolida() { nav.classList.toggle('solida', window.scrollY > 20); }
    navSolida();
    window.addEventListener('scroll', navSolida, { passive: true });

    // Menú móvil
    var hamb = document.getElementById('hamb');
    var links = document.getElementById('navLinks');
    hamb.addEventListener('click', function () { links.classList.toggle('abierto'); });
    links.querySelectorAll('a').forEach(function (a) {
        a.addEventListener('click', function () { links.classList.remove('abierto'); });
    });

    // Contadores
    function contar(el) {
        var fin = parseInt(el.getAttribute('data-contar'), 10) || 0;
        if (reducido || fin === 0) { el.textContent = fin.toLocaleString('es-CO'); return; }
        var t0 = null, dur = 1400;
        function paso(t) {
            if (!t0) { t0 = t; }
            var p = Math.min((t - t0) / dur, 1);
            var e = 1 - Math.pow(1 - p, 3);
            el.textContent = Math.round(fin * e).toLocaleString('es-CO');
            if (p < 1) { requestAnimationFrame(paso); }
        }
        el.textContent = '0';
        requestAnimationFrame(paso);
    }

    // Aparición al hacer scroll
    var vistos = new IntersectionObserver(function (entradas) {
        entradas.forEach(function (en) {
            if (!en.isIntersecting) { return; }
            var el = en.target;
            el.classList.add('ver');
            el.querySelectorAll('[data-contar]').forEach(contar);
            if (el.hasAttribute('data-contar')) { contar(el); }
            vistos.unobserve(el);
        });
    }, { threshold: 0.15, rootMargin: '0px 0px -40px 0px' });
    document.querySelectorAll('.rv').forEach(function (el) { vistos.observe(el); });

    // Inclinación 3D del navegador del hero
    var tilt = document.getElementById('tilt');
    var vis = tilt && tilt.parentElement;
    if (tilt && !reducido && window.matchMedia('(hover: hover)').matches) {
        vis.addEventListener('mousemove', function (e) {
            var r = vis.getBoundingClientRect();
            var x = (e.clientX - r.left) / r.width - 0.5;
            var y = (e.clientY - r.top) / r.height - 0.5;
            tilt.style.transform = 'rotateY(' + (x * 6) + 'deg) rotateX(' + (-y * 4) + 'deg)';
        });
        vis.addEventListener('mouseleave', function () { tilt.style.transform = ''; });
    }

    // Línea del recorrido que se llena con el scroll
    var linea = document.getElementById('linea');
    function progreso() {
        if (!linea) { return; }
        var r = linea.getBoundingClientRect();
        var alto = window.innerHeight;
        var p = (alto * 0.85 - r.top) / (r.height + alto * 0.35);
        linea.style.setProperty('--prog', Math.max(0, Math.min(1, p)).toFixed(3));
    }
    progreso();
    window.addEventListener('scroll', progreso, { passive: true });

    // Buscador INVIMA que escribe solo
    var escribe = document.querySelector('.escribe');
    var res = document.querySelector('.bq-res');
    if (escribe) {
        var palabras = escribe.getAttribute('data-palabras').split('|');
        var i = 0, j = 0, borrando = false;
        if (reducido) {
            escribe.textContent = palabras[0];
            res.classList.add('ver');
        } else {
            (function tecla() {
                var w = palabras[i];
                if (!borrando) {
                    j++;
                    escribe.textContent = w.slice(0, j);
                    if (j === w.length) {
                        res.classList.add('ver');
                        borrando = true;
                        return setTimeout(tecla, 1900);
                    }
                    return setTimeout(tecla, 85);
                }
                res.classList.remove('ver');
                j--;
                escribe.textContent = w.slice(0, j);
                if (j === 0) {
                    borrando = false;
                    i = (i + 1) % palabras.length;
                    return setTimeout(tecla, 350);
                }
                setTimeout(tecla, 35);
            })();
        }
    }

    // Bitácora de auditoría que se va llenando
    var log = document.getElementById('log');
    if (log) {
        var filas = Array.prototype.slice.call(log.children);
        var obsLog = new IntersectionObserver(function (en) {
            if (!en[0].isIntersecting) { return; }
            obsLog.disconnect();
            filas.forEach(function (li, k) {
                setTimeout(function () {
                    li.classList.add('ver', 'nuevo');
                    setTimeout(function () { li.classList.remove('nuevo'); }, 900);
                }, reducido ? 0 : 350 * k);
            });
        }, { threshold: 0.3 });
        obsLog.observe(log);
    }
})();
