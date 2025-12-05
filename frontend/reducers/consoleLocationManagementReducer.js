import actionTypes from './actionTypes.json'

export default function consoleLocationManagementReducer(state = { consoleLocationManagement: false, formInstance: undefined, formId: '' }, action) {
  switch (action.type) {
    case actionTypes.WE_ARE_IN_THE_CONSOLE_LOCATION_MANAGEMENT:
      return { ...state, consoleLocationManagement: true }
    case actionTypes.WE_LEFT_THE_CONSOLE_LOCATION_MANAGEMENT:
      return { ...state, consoleLocationManagement: false }
    case actionTypes.LOCATION_FORM_INSTANCE:
      return { ...state, formInstance: action.payload.formInstance, formId: action.payload.formId }
    default: return state
  }
}
