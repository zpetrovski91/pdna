import { React, PropTypes, Loading, createHashHistory, connect } from 'perun-core'
const hashHistory = createHashHistory()
import useMount from './helpers/hooks/useMount'
import CONSTANTS from './helpers/constants/constants'
const { ROOT_LOCATION_FIELD_NAME } = CONSTANTS
import { getGroupsPerUser, getCards } from './helpers/permissions'
import { getRootLocation } from './helpers/location'
import getCurrency from './helpers/getCurrency'
import { generateCardsContainer, transformTheIdScreen } from './helpers/ui'

const Dala = ({ session, gettingThePermissions, cardTitles, rootLocation, currency }, context) => {
  useMount(() => {
    transformTheIdScreen('main_menu', context)
    getGroupsPerUser(session, hashHistory, context)
    getCards(session, context)
    if (!rootLocation) {
      getRootLocation(session, ROOT_LOCATION_FIELD_NAME)
    }
    if (!currency) {
      getCurrency(session)
    }
  })

  let component = <Loading />
  !gettingThePermissions && cardTitles && (component = generateCardsContainer(cardTitles, context))
  return component
}

Dala.contextTypes = {
  intl: PropTypes.object.isRequired
}

Dala.propTypes = {
  session: PropTypes.string,
  gettingThePermissions: PropTypes.bool,
  cardTitles: PropTypes.array,
  rootLocation: PropTypes.object,
  currency: PropTypes.string
}

const mapStateToProps = state => ({
  session: state.security.svSession,
  gettingThePermissions: state.permissions.loading,
  cardTitles: state.permissions.cardTitles,
  rootLocation: state.rootLocation.location,
  currency: state.currency.currentCurrency
})

export default connect(mapStateToProps)(Dala)
