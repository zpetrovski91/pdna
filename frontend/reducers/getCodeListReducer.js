import actionTypes from './actionTypes.json'

export default function getCodeListReducer(state = { codeList: undefined }, action) {
  switch (action.type) {
    case actionTypes.GETTING_THE_CODE_LIST:
      return { ...state }
    case actionTypes.GOT_THE_CODE_LIST:
      return { ...state, codeList: action.payload }
    case actionTypes.RESET_THE_CODE_LIST:
    case actionTypes.FAILED_TO_GET_THE_CODE_LIST:
      return { ...state, codeList: undefined }
    default: return state
  }
}
