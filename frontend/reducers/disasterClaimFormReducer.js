import actionTypes from './actionTypes.json'

export default function disasterClaimFormReducer(state = {
  weAreRegisteringAClaimFromDisasterManagement: false,
  selectedDisasterName: '',
  selectedTargetType: ''
}, action) {
  switch (action.type) {
    case actionTypes.WE_ARE_REGISTERING_A_CLAIM_FROM_DISASTER_MANAGEMENT:
      return {
        ...state,
        weAreRegisteringAClaimFromDisasterManagement: action.payload.weAreRegisteringAClaimFromDisasterManagement,
        selectedDisasterName: action.payload.selectedDisasterName
      }
    case actionTypes.SELECTED_TARGET_TYPE:
      return { ...state, selectedTargetType: action.payload }
    default: return state
  }
}
