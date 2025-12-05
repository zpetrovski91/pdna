import actionTypes from './actionTypes.json'

export default function disasterObjIdReducer(state = {
    disasterLocationObjId: undefined
}, action) {
    switch (action.type) {
        case actionTypes.GOT_THE_DISASTER__OBJ_ID:
            return {
                ...state, disasterObjId: action.payload
            }
        case actionTypes.RESET_THE_DISASTER__OBJ_ID:
            return {
                ...state, disasterObjId: undefined
            }
        default: return state
    }
}
