import actionTypes from './actionTypes.json'

export default function selectedClaimReducer(state = { locationObjId: undefined, objectTypeId: undefined }, action) {
  switch (action.type) {
    case actionTypes.GET_THE_CLAIM_LOCATION_OBJ_ID:
      return { ...state, locationObjId: action.payload }
    case actionTypes.GET_THE_CLAIM_OBJECT_TYPE_ID:
      return { ...state, objectTypeId: action.payload }
    default: return state
  }
}
