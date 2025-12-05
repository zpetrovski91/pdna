import actionTypes from './actionTypes.json'

export default function disasterLocationObjIdReducer(state = { disasterLocationObjId: undefined
}, action) {
    switch (action.type) {
        case actionTypes.GOT_THE_DISASTER_LOCATION_OBJ_ID:
            return { ...state, disasterLocationObjId: action.payload
        }
        case actionTypes.RESET_THE_DISASTER_LOCATION_OBJ_ID:
            return {...state, disasterLocationObjId: undefined
        }
        default: return state
    }
}