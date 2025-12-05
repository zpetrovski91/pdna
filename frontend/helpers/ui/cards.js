import { React, Link } from 'perun-core'
import { isValidArray } from '../utils'
import { getMainLabel } from '../labels'
import icons from '../../svg/cardIcons'

const generateCards = (cardTitles, context) => {
  return cardTitles.map(cardTitle => (
    <Link to={`/main/dala/${cardTitle}`} key={cardTitle} id={cardTitle} className={`card-m modWindow-m`}>
      <div id='svg-container' className={'container-m'}>{icons[cardTitle]}</div>
      <div className='cardBody-m' title={getMainLabel(`${cardTitle}_management`, context)}>
        <h5 className='cardTitle-m'>{getMainLabel(`${cardTitle}_management`, context)}</h5>
      </div>
    </Link>
  ))
}

const generateCardsContainer = (cardTitles, context) => {
  let cardsContainer = <></>
  if (isValidArray(cardTitles, 1)) {
    const numOfCards = cardTitles.length
    const containerId = numOfCards < 5 ? 'modMainGridOneRow' : 'modMainGrid'
    const containerClassName = numOfCards < 5 ? 'modMainGridOneRow' : 'modMainGrid-m'
    cardsContainer = <div id={containerId} className={containerClassName}>{generateCards(cardTitles, context)}</div>
  }

  return cardsContainer
}

export default generateCardsContainer
