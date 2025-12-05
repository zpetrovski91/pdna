import actionTypes from './actionTypes.json'

export default function dalPerRegionReducer(state = { dalsPerRegion: undefined }, action) {
  switch (action.type) {
    case actionTypes.GOT_THE_DALS_PER_REGION:
      return { ...state, dalsPerRegion: action.payload }
    case actionTypes.FAILED_TO_GET_THE_DALS_PER_REGION:
    case actionTypes.RESET_DALS_PER_REGION:
      return { ...state, dalsPerRegion: undefined }
    default: return state
  }
}
