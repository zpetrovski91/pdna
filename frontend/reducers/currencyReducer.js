import actionTypes from './actionTypes.json'

export default function currencyReducer(state = { currentCurrency: undefined }, action) {
  switch (action.type) {
    case actionTypes.GET_THE_CURRENT_CURRENCY:
      return { ...state, currentCurrency: action.payload }
    case actionTypes.FAILED_TO_GET_THE_CURRENT_CURRENCY:
      return { ...state, currentCurrency: undefined }
    default: return state
  }
}
