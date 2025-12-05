import { ComponentManager, redux, axios } from 'perun-core'
const { store, updateSelectedRows, lastSelectedItem } = redux

/**
 * Check if two values are strings & have the same value (i.e. compare them)
 * 
 * The `localeCompare` method on the `String` interface returns `0` if the values are equal &
 * a negative (`-1` for example) or a positive number (`1` for example) if the first value is shorter or longer than the second one, respectively
 * 
 * @param {any} firstValue The first value to be checked & compared
 * @param {any} secondValue The second value to be checked & compared
 */
export function strcmp(firstValue, secondValue) {
  // First, check if both of the values are strings
  if ((typeof firstValue === 'string' && typeof secondValue === 'string') || (firstValue instanceof String && secondValue instanceof String)) {
    // If both of the values are strings, compare them & return the result as a boolean value
    return firstValue.localeCompare(secondValue, undefined, { sensitivity: 'base' }) === 0 ? true : false
  } else {
    return false
  }
}

/**
 * Check if a value is an array (and if it has an arbitrary number of elements)
 * @param {any} value The first param to be checked & compared
 * @param {number} numOfElements A number of elements in the array
 */
export function isValidArray(value, numOfElements) {
  if (numOfElements) {
    return Array.isArray(value) && value.length >= numOfElements
  } else {
    return Array.isArray(value)
  }
}

/**
 * Handles the selection of multiple grid rows by dispatching a redux action
 * @param  {array} selectedRows The selected rows in the grid instance
 * @param  {string} gridId The ID of the grid instance
 */
export function handleRowSelection(selectedRows, gridId) {
  store.dispatch(updateSelectedRows(selectedRows, gridId))
}

/**
 * Sets the saveExecuted flag to false for the requested form instance
 * @param  {string} tableName The table name contained in the form instance ID
 */
export function resetFormSaveState(tableName) {
  ComponentManager.setStateForComponent(`${tableName}_FORM`, null, { saveExecuted: false })
}

/**
 * Dispatches a redux action which adds the clicked (selected) row to the application state
 * @param  {string} gridId The ID of the grid instance
 * @param  {object} row The clicked row from the grid instance
 */
export function selectObject(gridId, row) {
  store.dispatch(lastSelectedItem(gridId, row))
}

/**
 * Filters out falsy values from an object
 * @param  {object} obj The object from which the falsy values need to be filtered out
 */
export function filterFalsy(obj) {
  return Object.keys(obj).reduce((acc, key) => {
    if (obj[key]) {
      acc[key] = obj[key]
    }
    return acc
  }, {})
}

/**
 * Flattens a nested object
 * @param  {object} obj The object that needs to be flattened
 */
export function flattenObject(obj) {
  const flattened = {}
  Object.keys(obj).forEach((key) => {
    if (strcmp(typeof obj[key], 'object') && obj[key] !== null) {
      Object.assign(flattened, flattenObject(obj[key]))
    } else {
      flattened[key] = obj[key]
    }
  })
  return flattened
}

/**
 * Converts a JSON object to an encoded URI string
 * @param  {object} json The JSON object that needs to be converted
 * @param  {boolean} shouldStringify Should arrays or objects be stringified
 */
export function jsonToURI(json, shouldStringify) {
  let arr = []
  for (let property in json) {
    if (Object.prototype.hasOwnProperty.call(json, property) && json[property] !== undefined) {
      if (shouldStringify && strcmp(typeof json[property], 'object')) {
        if (Array.isArray(json[property])) {
          arr.push(encodeURIComponent(property) + '=' + encodeURIComponent(json[property].toString()))
        } else {
          arr.push(encodeURIComponent(property) + '=' + encodeURIComponent(JSON.stringify(json[property])))
        }
      } else {
        arr.push(encodeURIComponent(property) + '=' + encodeURIComponent(json[property]))
      }
    }
  }
  return arr.join('&')
}

/**
 * Converts a JSON object to an encoded URI string (the simplified variant of the function above)
 * 
 * `Note:` This one will not check for falsy values in the object supplied as an argument
 * @param  {object} json The JSON object that needs to be converted
 */
export function simpleJsonToURI(json) {
  return new URLSearchParams(json).toString()
}

/**
 * A function used for restricting the type of value a user can enter in an
 * input of type 'text' (example: only a numeric value or a numeric value in
 * a certain range)
 * @param  {HTMLInputElement} input The input whose value we want to restrict
 * @param  {RegExp} inputFilter The filter which will be applied to the input
 * (the filter will be a regular expression)
 */
export function setInputFilter(input, inputFilter) {
  ['input', 'keydown', 'keyup', 'mousedown', 'mouseup', 'select', 'contextmenu', 'drop'].forEach(function (event) {
    input.addEventListener(event, function () {
      if (inputFilter(this.value)) {
        this.oldValue = this.value
        this.oldSelectionStart = this.selectionStart
        this.oldSelectionEnd = this.selectionEnd
      } else if (Object.prototype.hasOwnProperty.call(this, 'oldValue')) {
        this.value = this.oldValue
        this.setSelectionRange(this.oldSelectionStart, this.oldSelectionEnd)
      } else {
        this.value = ''
      }
    })
  })
}

/**
 * A function used for disabling a group of events on a given input field
 * @param  {HTMLInputElement} input The input on which we want to disable the events
 */
export function disableEvents(input) {
  const events = ['input', 'keydown', 'keyup', 'mousedown', 'mouseup', 'select', 'contextmenu', 'drop']
  events.forEach(function (event) { input.addEventListener(event, function (e) { e.preventDefault() }) })
}

export const checkForPermission = (session, permcode, callback) => {
  let url = `${window.server}/WsConf/checkUserActionPermission/${session}/${permcode}`
  axios.get(url).then(res => {
    if (callback) {
      callback(res.data)
    }
    return res.data
  }).catch(err => console.error(err))
}

export const getDynamicKey = () => {
  return (+ new Date() + Math.floor(Math.random() * 999999)).toString(36)
}

/**
 * Get the initial dependent dropdown from the UI schema object of a form
 * @param  {object} uiSchema The UI schema of the form containing a dependent dropdown
 */
export const getInitialDependentDropdown = (uiSchema) => {
  let initialDependentDropdown = null
  for (const property in uiSchema) {
    if (uiSchema[property]['ui:widget'] && uiSchema[property]['ui:widget'] === 'DependencyDropdown') {
      return {
        fieldName: property,
        ...uiSchema[property]
      }
    }
    if (uiSchema[property] instanceof Object) {
      initialDependentDropdown = getInitialDependentDropdown(uiSchema[property])
      if (initialDependentDropdown) {
        break
      }
    }
  }
  return initialDependentDropdown
}

/**
 * Get the next dependent dropdown from the UI schema object of a form by using the previous field name
 * @param  {object} uiSchema The UI schema of the form containing a dependent dropdown
 * @param  {string} prevFieldName The name of the previous field
 */
export const getNextDependentDropdown = (uiSchema, prevFieldName) => {
  let nextDropdown = null
  for (const property in uiSchema) {
    if (uiSchema[property]?.dependentOnField && uiSchema[property]?.dependentOnField === prevFieldName) {
      return {
        fieldName: property,
        ...uiSchema[property]
      }
    }
    if (uiSchema[property] instanceof Object) {
      nextDropdown = getNextDependentDropdown(uiSchema[property], prevFieldName)
      if (nextDropdown) {
        break
      }
    }
  }
  return nextDropdown
}

/**
 * A function for downloading files, instead of opening them in a new tab
 * @param  {Blob} response The response containing the file to be downloaded
 * @param  {String} fallbackFileName A fallback name for the file, in case it doesn't exist in the response headers
 * @param  {Function} callback An optional callback function
 */
export function downloadFile(response, fallbackFileName,) {
  let finalFileName = fallbackFileName || 'file'
  const resHeaders = response.headers
  // Check if the Content-Disposition header exists
  if (resHeaders['content-disposition']) {
    // If it does, it should contain the file name
    const fileName = resHeaders['content-disposition']?.split('=')[1]
    if (fileName) {
      finalFileName = fileName
    }
  }

  // Create an anchor element, append it to the body & don't display it
  const a = document.createElement('a')
  document.body.appendChild(a)
  a.style.display = 'none'
  // Create the download URL for the Blob we got as a response
  const url = window.URL.createObjectURL(response.data)
  // Set the href of the anchor element to the URL
  a.href = url
  // Set the download attribute of the anchor element to the file name
  a.download = finalFileName.trim()
  // Synthetically click the anchor element
  a.click()
  // Remove the previously created URL from the window object
  window.URL.revokeObjectURL(url)
  // Remove the anchor element
  a.remove()

}