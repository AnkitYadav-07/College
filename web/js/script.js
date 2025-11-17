// Form validation
document.addEventListener('DOMContentLoaded', function() {
    // Add any client-side validation or dynamic functionality here
    console.log('College Portal loaded successfully');

    // Auto-hide alerts after 5 seconds
    const alerts = document.querySelectorAll('.alert');
    alerts.forEach(alert => {
        setTimeout(() => {
            alert.style.opacity = '0';
            setTimeout(() => alert.remove(), 300);
        }, 5000);
    });
});
