import actionTypes from './actionTypes.json'

export default function additionalDependentDropdownDataReducer(state = { additionalData: undefined }, action) {
  switch (action.type) {
    case actionTypes.ADDITIONAL_DEPENDENT_DROPDOWN_DATA:
      return { ...state, additionalData: action.payload }
    case actionTypes.RESET_THE_ADDITIONAL_DEPENDENT_DROPDOWN_DATA:
      return { ...state, additionalData: undefined }
    default: return state
  }
}
