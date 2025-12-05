import actionTypes from './actionTypes.json'

export default function rootLocationReducer(state = { loading: false, location: undefined }, action) {
  switch (action.type) {
    case actionTypes.GETTING_THE_ROOT_LOCATION:
      return { ...state, loading: true }
    case actionTypes.GOT_THE_ROOT_LOCATION:
      return { ...state, loading: false, location: action.payload }
    case actionTypes.FAILED_TO_GET_THE_ROOT_LOCATION:
      return { ...state, loading: false, location: undefined }
    default: return state
  }
}
