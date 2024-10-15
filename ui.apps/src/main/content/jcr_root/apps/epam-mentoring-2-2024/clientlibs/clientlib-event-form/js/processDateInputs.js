const EVENT_FORM_ID = "eventFrom";
const START_DATE_INPUT = "startDate";
const END_DATE_INPUT = "endDate";

document.getElementById(EVENT_FORM_ID).addEventListener("submit", function() {
    convertHtmlDatetimeFormatToJcrDateFormat(START_DATE_INPUT);
    convertHtmlDatetimeFormatToJcrDateFormat(END_DATE_INPUT);
});

function convertHtmlDatetimeFormatToJcrDateFormat(inputId) {
    var inputElement = document.getElementById(inputId);
    inputElement.type = "text";
    inputElement.value += ":00.000";
}