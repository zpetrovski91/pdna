export default function getCodeValue (code) {
  const codes = {
    state: '1',
    region: '2',
    municipality: '3',
    community: '4',
    village: '5'
  }

  return codes[code]
}
