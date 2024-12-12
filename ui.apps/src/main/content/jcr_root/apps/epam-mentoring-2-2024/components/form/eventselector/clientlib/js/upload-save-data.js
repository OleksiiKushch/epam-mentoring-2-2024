$(document).on('foundation-contentloaded', (event) => {
  const FIRST_INDEX = 0;
  const $target = $(event.target);

  let $eventSelectorMultifields;
  if (isEventselectorMultifield($target)) {
    $eventSelectorMultifields = $target;
  } else {
    $eventSelectorMultifields = $target.find('.eventselector-multifield');
    markExistsEventsAsNotChanged($eventSelectorMultifields);
    registerSubmitHandler();
  }
  registerUploadDataHandler($eventSelectorMultifields);

  function markExistsEventsAsNotChanged($eventSelectorMultifields) {
    $eventSelectorMultifields.addClass('not_changed');
  }

  // Remove the `not_changed` class if a field within `eventSelectorMultifield` with this class has been modified

  function registerSubmitHandler() {
    const dialogSubmit = $target.find('.cq-dialog-submit').get(FIRST_INDEX);
    $(dialogSubmit).on('click', () => {

      // check if dialog is valid

      const $multifieldItems = $target
        .find('.eventselector-multifield:not(.not-changed)') // .eventselector-multifield.changed
        .find('.coral3-Multifield-item');
      saveEventData($multifieldItems);

      async function saveEventData($multifieldItems) {
        for (let i = 0; i < $multifieldItems.length; i++) {
          const $multifieldItem = $($multifieldItems[i]);
          const path = getEventPath($multifieldItem).value;

          // Validate path
          if (!path) {
            return;
          }

          try {
            const response = await $.ajax({
              url: path,
              type: 'POST',
              data: prepareRequestDataForSaveEvent($multifieldItem),
            });

            const action = response.status === 201 ? 'created' : 'updated';
            console.log(`The event was successfully ${action} at the following path: '${path}'.`);
          } catch (error) {
            console.error(`Failed to save the event data at the following path: '${path}'.`);
            break;
          }
        }
      }
    });
  }

  function registerUploadDataHandler($eventSelectorMultifields) {
    $eventSelectorMultifields.find('.coral3-Multifield-item').each(function () {
      const $multifieldItem = $(this);
      const eventPath = getEventPath($multifieldItem);
      $(eventPath).on('change', (e) => {
        const path = $(e.target).val();

        // Validate path
        if (!path) {
          return;
        }

        $.ajax({
          url: `${path}.json`,
          type: 'GET',
          success: (response) => {
            fillEventSelectorFields($multifieldItem, response);
          },
          error: (response, textStatus, jqXHR) => {
            if (jqXHR === 'Not Found') {
              console.warn(`The event was not found at the following path: '${path}'.`);
            } else {
              console.error(`Failed to fetch event data for the following path: '${path}'.`);
            }
          },
        });
      });
    });
  }

  function isEventselectorMultifield($target) {
    return $target.get(FIRST_INDEX).classList.contains('eventselector-multifield');
  }

  function prepareRequestDataForSaveEvent($multifieldItem) {
    return {
      'jcr:primaryType': 'epm:event',
      name: getEventName($multifieldItem).value,
      startDate: getEventStartDate($multifieldItem).value,
      endDate: getEventEndDate($multifieldItem).value,
    };
  }

  function fillEventSelectorFields($multifieldItem, response) {
    getEventName($multifieldItem).value = response.name ?? '';
    getEventStartDate($multifieldItem).value = response.startDate;
    getEventEndDate($multifieldItem).value = response.endDate;
  }

  // The selector `input[name="eventPath"]` is necessary because, before the full dialog is completely loaded,
  // all composite multifield item fields have unstructured names
  // (e.g., `name="eventPath"` instead of the expected `name="./events/item0/eventPath"`).
  // No other fields (like `eventName` or `eventStartDate`) are needed at this stage.
  // However, `eventPath` is required to register a `change` handler for existing items (events)
  // and their browser path fields (inputs) in the following component dialog.
  function getEventPath($multifieldItem) {
    return $multifieldItem
      .find('input[name^="./events/item"][name$="/eventPath"], input[name="eventPath"]')
      .get(FIRST_INDEX);
  }

  function getEventName($multifieldItem) {
    return $multifieldItem
      .find('input[name^="./events/item"][name$="/eventName"]')
      .get(FIRST_INDEX);
  }

  function getEventStartDate($multifieldItem) {
    return $multifieldItem
      .find('coral-datepicker[name^="./events/item"][name$="/eventStartDate"]')
      .get(FIRST_INDEX);
  }

  function getEventEndDate($multifieldItem) {
    return $multifieldItem
      .find('coral-datepicker[name^="./events/item"][name$="/eventEndDate"]')
      .get(FIRST_INDEX);
  }
});
