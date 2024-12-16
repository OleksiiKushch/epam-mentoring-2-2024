$(document).on('foundation-contentloaded', (event) => {
  const FIRST_INDEX = 0;
  const $target = $(event.target);

  let $eventSelectorMultifields;
  if (isEventselectorMultifield($target)) {
    $eventSelectorMultifields = $target;
    const $newMultifieldItem = $eventSelectorMultifields.find('.coral3-Multifield-item').last();
    $newMultifieldItem.addClass('changed');
    registerUploadDataHandler($newMultifieldItem);
  } else {
    $eventSelectorMultifields = $target.find('.eventselector-multifield');
    registerChangeItemHandler($eventSelectorMultifields);
    registerSubmitHandler();
    registerUploadDataHandler($eventSelectorMultifields.find('.coral3-Multifield-item'));
  }

  function registerChangeItemHandler($eventSelectorMultifields) {
    $eventSelectorMultifields.find('.coral-Form-field').each(function () {
      const $multifieldItemField = $(this);
      $multifieldItemField.data('initial-value', $multifieldItemField.val());
      $multifieldItemField.on('change', function (e) {
        const $self = $(e.target);
        const initialValue = $self.data('initial-value');
        const currentValue = $self.val();
        if (initialValue !== currentValue) {
          const $multifieldItem = $(e.target.closest('.coral3-Multifield-item'));
          $multifieldItem.addClass('changed');
        }
      });
    });
  }

  function registerSubmitHandler() {
    const dialogSubmit = $target.find('.cq-dialog-submit').get(FIRST_INDEX);
    $(dialogSubmit).on('click', () => {

        let allMultifieldItemsValid = true;
        const $multifieldItems = $target.find('.coral3-Multifield-item');
        $multifieldItems.each(function() {
            if ($(this).find('.is-invalid').length > 0) {
                allMultifieldItemsValid = false;
                return false;
            }
        });

        if (!allMultifieldItemsValid) {
            console.error('Invalid form submission.');
            return;
        }

      const $multifieldChangedItems = $target
        .find('.eventselector-multifield')
        .find('.coral3-Multifield-item.changed');
      saveEventData($multifieldChangedItems);

      async function saveEventData($multifieldChangedItems) {
        for (let i = 0; i < $multifieldChangedItems.length; i++) {
          const $multifieldItem = $($multifieldChangedItems.get(i));
          const path = getEventPath($multifieldItem).value;

          if (!isValidatePath(path)) {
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

  function registerUploadDataHandler($multifieldItem) {
    $multifieldItem.each(function () {
      const $multifieldItem = $(this);
      const eventPath = getEventPath($multifieldItem);
      $(eventPath).on('change', (e) => {
        const path = $(e.target).val();

        if (!isValidatePath(path)) {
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

  // Simple validation before making AJAX requests to prevent them if the path is empty
  // TODO: Maybe add some additional validation, such as checking for prohibited characters
  function isValidatePath(path) {
    if (!path) {
    return false;
  }
  return true;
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
