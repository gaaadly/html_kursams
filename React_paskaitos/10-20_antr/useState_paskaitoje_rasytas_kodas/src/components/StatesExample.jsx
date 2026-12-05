import { useState } from "react";
import { MdDelete } from "react-icons/md";
import { nanoid } from "nanoid";

function StatesExample() {
  const [points, setPoints] = useState(5);
  const [book, setBook] = useState({
    title: "Harry Potter",
    author: "JK Rowling",
  });

  const [tasks, setTasks] = useState([]);
  const [task, setTask] = useState("");

  //event handlers***********************************************
  const addPoints = () => {
    setPoints((points) => points + 2);
  };

  const bookChange = () => {
    setBook((book) => {
      return {
        ...book,
        title: "hfg hdfghdg jdgdjgr",
        price: 30,
      };
    });
  };

  const addTaskToList = () => {
    if (task === "") {
      alert("Įveskite užduotį");
      return;
    }
    setTasks([...tasks, task]);
    setTask("");
  };

  const deleteTask = (taskTodelete) => {
    const newTaskList = tasks.filter((t) => t != taskTodelete);
    setTasks(newTaskList);
  };
  // *****************************************************************

  return (
    <div>
      <button onClick={addPoints}> Add 2 points</button>
      <p>{points}</p>
      <div style={{ backgroundColor: "gray", padding: "1rem" }}>
        <p>Book title: {book.title}</p>
        <p>Author: {book.author}</p>
        <p>
          {book.price && "Price:"}
          {book.price}
        </p>
        <button onClick={bookChange}>Change book</button>
      </div>
      <div className="bg-cyan-100 p-2 mt-2">
        <input
          type="text"
          placeholder="Enter new task"
          className="border"
          value={task}
          onChange={(event) => setTask(event.target.value)}
        ></input>
        <button className="bg-blue-600 p-2" onClick={addTaskToList}>
          Add task
        </button>
        <h1>Todo list</h1>
        <ul className="list-disc m-5">
          {tasks.map((task) => (
            <li className="flex flex-row content-center" key={nanoid()}>
              {task}
              <button
                className="text-fuchsia-800"
                onClick={() => deleteTask(task)}
              >
                <MdDelete />
              </button>
            </li>
          ))}
        </ul>
      </div>
    </div>
  );
}

export default StatesExample;

//užduotis
// Susikurti state su pradine reikšme "John", sukurti mygtuką kurį paspaudus vardas John pasikeistų į Jūsų vardą.
