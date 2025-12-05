import actionTypes from './actionTypes.json'

export default function disasterClaimMainRegistrationReducer(state = {
  disasterName: '', disasterObjId: 0
}, action) {
  switch (action.type) {
    case actionTypes.GET_THE_SELECTED_DISASTER_VALUES:
      return { ...state, disasterName: action.payload.disasterName, disasterObjId: action.payload.disasterObjId }
    case actionTypes.RESET_THE_SELECTED_DISASTER_VALUES:
      return { ...state, disasterName: '', disasterObjId: 0 }
    default: return state
  }
}
