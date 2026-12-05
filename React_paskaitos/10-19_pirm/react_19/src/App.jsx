const users = [
    { id: 1, name: "Asta", role: "Admin", skills: ["HTML", "CSS", "Java"] },
    { id: 2, name: "Mantas", role: "Editor", skills: ["JavaScript", "CSS"] },
    {
        id: 3,
        name: "Ieva",
        role: "Viewer",
        skills: ["HTML", "CSS", "C#", "Python"],
    },
    {
        id: 4,
        name: "Ieva",
        role: "Viewer",
        skills: ["HTML", "CSS", "C#", "Python"],
    },
];

// import FruitList from './components/fruitlist'
import Users from './components/Users'
// import Book from './components/Users'
import './App.css'

function App() {
  return (
    <>
      <Users users={users}/>
      {/* <Users/>;
    <FruitList/>; */}
    </>
  )
}

export default App
