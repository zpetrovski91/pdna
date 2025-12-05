import actionTypes from './actionTypes.json'

export default function coordinatesReducer(state = { coordinates: undefined, disasterClaimCoordinates: undefined }, action) {
  switch (action.type) {
    case actionTypes.GOT_THE_COORDINATES:
      return { ...state, coordinates: action.payload }
    case actionTypes.GOT_THE_DISASTER_CLAIM_COORDINATES:
    case actionTypes.GOT_THE_DISASTER_COORDINATES: {
      const { payload: { coordinates, numOfAssetClaims } } = action
      return { ...state, disasterClaimCoordinates: { coordinates, numOfAssetClaims } }
    }
    case actionTypes.FAILED_TO_GET_THE_COORDINATES:
    case actionTypes.RESET_THE_COORDINATES:
      return { ...state, coordinates: undefined }
    case actionTypes.FAILED_TO_GET_THE_DISASTER_CLAIM_COORDINATES:
    case actionTypes.FAILED_TO_GET_THE_DISASTER_COORDINATES:
    case actionTypes.RESET_THE_DISASTER_CLAIM_COORDINATES:
    case actionTypes.RESET_THE_DISASTER_COORDINATES:
      return { ...state, disasterClaimCoordinates: undefined }
    default: return state
  }
}
