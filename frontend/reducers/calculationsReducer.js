import actionTypes from './actionTypes.json'

const initialState = { calculations: [], dalCalculations: [], loading: false }
export default function calculationsReducer(state = initialState, action) {
  switch (action.type) {
    case actionTypes.GETTING_THE_BASIC_CALCULATIONS:
    case actionTypes.GETTING_THE_DAL_CALCULATIONS:
    case actionTypes.PAIRING_AND_EXTENDING_THE_CALCULATIONS:
      return { ...state, loading: true }
    case actionTypes.GOT_THE_BASIC_CALCULATIONS:
      return { ...state, calculations: action.payload, loading: false }
    case actionTypes.GOT_THE_DAL_CALCULATIONS:
      return { ...state, dalCalculations: action.payload, loading: false }
    case actionTypes.FINISHED_PAIRING_AND_EXTENDING_THE_CALCULATIONS:
      return { ...state, loading: false }
    case actionTypes.GOT_THE_EXTENDED_BASIC_CALCULATIONS:
      return { ...state, calculations: action.payload }
    case actionTypes.NO_BASIC_CALCULATIONS_FOUND:
    case actionTypes.FAILED_TO_GET_THE_BASIC_CALCULATIONS:
      return { ...state, calculations: [], loading: false }
    case actionTypes.NO_DAL_CALCULATIONS_FOUND:
    case actionTypes.FAILED_TO_GET_THE_DAL_CALCULATIONS:
      return { ...state, dalCalculations: [], loading: false }
    case actionTypes.RESET_THE_CALCULATIONS:
      return { ...state, calculations: [], dalCalculations: [], loading: false }
    default: return state
  }
}
