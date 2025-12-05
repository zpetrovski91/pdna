import { React, PropTypes, ComponentManager, createHashHistory } from 'perun-core'
const { useEffect, useReducer } = React
import useMount from '../../helpers/hooks/useMount'
const hashHistory = createHashHistory()
import BackButton from '../Misc/BackButton'
import SideMenu from './SideMenu'
import { Users, UserGroups, Currency, Location } from '.'
import { transformTheIdScreen } from '../../helpers/ui'
import { strcmp } from '../../helpers/utils'

const AdminConsole = (_props, context) => {
  const initialState = { component: undefined, selectedSideMenuItem: '' }
  const reducer = (currState, update) => ({ ...currState, ...update })
  const [state, setState] = useReducer(reducer, initialState)

  // Destructured values from the component state
  const { selectedSideMenuItem, component } = state
  // Hook to mimic the componentDidMount lifecycle method
  useMount(() => transformTheIdScreen('admin_console', context))
  // Side effect hook, mimicking componentDidUpdate & componentWillUnmount
  useEffect(() => {
    const gridId = `${selectedSideMenuItem.toUpperCase()}_GRID`
    const resetGridState = () => ComponentManager.cleanComponentReducerState(gridId)
    resetGridState()
    return () => resetGridState()
  }, [selectedSideMenuItem])

  const handleSideMenuClick = (actionType, item) => {
    setState({ selectedSideMenuItem: item, component: undefined })
    switch (true) {
      case strcmp(actionType, 'users'):
        setState({ component: <Users hashHistory={hashHistory} /> })
        break;
      case strcmp(actionType, 'groups'):
        setState({ component: <UserGroups /> })
        break;
      case strcmp(actionType, 'currency'):
        setState({ component: <Currency hashHistory={hashHistory} /> })
        break;
      case strcmp(actionType, 'location'):
        setState({ component: <Location /> })
        break;
      default: break;
    }
  }

  return <div id='container' className={'flex-container-sm'}>
    <div className={'container-sm'}>
      <BackButton id='main-screen' to='/' containerClassName='mb-n2 mt-2 ml-2' />
      <SideMenu selectedSideMenuItem={selectedSideMenuItem} handleSideMenuClick={handleSideMenuClick} context={context} />
    </div>
    <div className='sideMenu-data-container'>{component}</div>
  </div>
}

AdminConsole.contextTypes = {
  intl: PropTypes.object.isRequired
}

export default AdminConsole
