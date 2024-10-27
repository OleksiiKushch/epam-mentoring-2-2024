document.addEventListener("DOMContentLoaded", function() {
    document.querySelectorAll("form").forEach(form => {
        form.addEventListener("submit", function(event) {
            form.querySelectorAll("input[type='datetime-local']").forEach(input => {
                convertHtmlDatetimeFormatToJcrDateFormat(input);
            });
        });
    });
});

function convertHtmlDatetimeFormatToJcrDateFormat(inputElement) {
    inputElement.type = "text";
    inputElement.value += ":00.000";
}