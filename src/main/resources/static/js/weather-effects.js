/* ==========================================================================
   WEATHER FORECAST APPLICATION - CANVAS PARTICLE EFFECTS ENGINE
   ========================================================================== */

document.addEventListener('DOMContentLoaded', () => {
    const canvas = document.getElementById('weather-canvas');
    if (!canvas) return;

    const ctx = canvas.getContext('2d');
    let width = canvas.width = window.innerWidth;
    let height = canvas.height = window.innerHeight;

    window.addEventListener('resize', () => {
        width = canvas.width = window.innerWidth;
        height = canvas.height = window.innerHeight;
    });

    const activeTheme = document.body.dataset.weatherTheme || 'sunny';
    const particles = [];

    // Initialize particles based on weather condition theme
    if (activeTheme === 'rainy') {
        for (let i = 0; i < 120; i++) {
            particles.push({
                x: Math.random() * width,
                y: Math.random() * height,
                length: Math.random() * 20 + 10,
                speed: Math.random() * 8 + 10,
                opacity: Math.random() * 0.4 + 0.2
            });
        }
    } else if (activeTheme === 'snowy') {
        for (let i = 0; i < 80; i++) {
            particles.push({
                x: Math.random() * width,
                y: Math.random() * height,
                radius: Math.random() * 3 + 1,
                speedY: Math.random() * 1.5 + 0.5,
                speedX: Math.random() * 1 - 0.5,
                opacity: Math.random() * 0.7 + 0.3
            });
        }
    } else if (activeTheme === 'night') {
        for (let i = 0; i < 90; i++) {
            particles.push({
                x: Math.random() * width,
                y: Math.random() * height,
                radius: Math.random() * 1.5 + 0.5,
                alpha: Math.random(),
                alphaSpeed: Math.random() * 0.02 + 0.005
            });
        }
    }

    function animate() {
        ctx.clearRect(0, 0, width, height);

        if (activeTheme === 'rainy') {
            ctx.strokeStyle = 'rgba(186, 230, 253, 0.4)';
            ctx.lineWidth = 1.5;
            particles.forEach(p => {
                ctx.beginPath();
                ctx.moveTo(p.x, p.y);
                ctx.lineTo(p.x - 2, p.y + p.length);
                ctx.stroke();

                p.y += p.speed;
                p.x -= 0.5;

                if (p.y > height) {
                    p.y = -20;
                    p.x = Math.random() * width;
                }
            });
        } else if (activeTheme === 'snowy') {
            ctx.fillStyle = 'rgba(255, 255, 255, 0.8)';
            particles.forEach(p => {
                ctx.beginPath();
                ctx.arc(p.x, p.y, p.radius, 0, Math.PI * 2);
                ctx.fill();

                p.y += p.speedY;
                p.x += p.speedX;

                if (p.y > height) {
                    p.y = -10;
                    p.x = Math.random() * width;
                }
            });
        } else if (activeTheme === 'night') {
            particles.forEach(p => {
                ctx.fillStyle = `rgba(255, 255, 255, ${p.alpha})`;
                ctx.beginPath();
                ctx.arc(p.x, p.y, p.radius, 0, Math.PI * 2);
                ctx.fill();

                p.alpha += p.alphaSpeed;
                if (p.alpha > 1 || p.alpha < 0.1) {
                    p.alphaSpeed = -p.alphaSpeed;
                }
            });
        }

        requestAnimationFrame(animate);
    }

    if (particles.length > 0) {
        animate();
    }
});
